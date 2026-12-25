package com.app.quantitymeasurement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.app.quantitymeasurement.repository.UserAccountRepository;
import com.jayway.jsonpath.JsonPath;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

// Registers, logs in and logs out through real requests. The Google settings are made up; Google itself is not called.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
        properties = {"GOOGLE_CLIENT_ID=test-id", "GOOGLE_CLIENT_SECRET=test-secret"})
class LoginTests {

    private static final String ERRORED = "/api/v1/quantities/history/errored";
    private static final String BODY = """
            {
              "thisQuantityDTO": {"value": 1.0, "unit": "FEET", "measurementType": "LengthUnit"},
              "thatQuantityDTO": {"value": 12.0, "unit": "INCHES", "measurementType": "LengthUnit"}
            }""";

    @LocalServerPort
    private int port;

    @Autowired
    private UserAccountRepository users;

    @Autowired
    private QuantityMeasurementRepository records;

    private TestBrowser browser;

    @BeforeEach
    void openLoginPage() throws Exception {
        users.deleteAll();
        records.deleteAll();
        browser = new TestBrowser(port, Redirect.NEVER);
        assertEquals(200, browser.get("/login.html").statusCode());
    }

    private static String message(HttpResponse<String> response) {
        return JsonPath.read(response.body(), "$.message");
    }

    @Test
    void testWithoutLogin() throws Exception {
        HttpResponse<String> page = browser.get("/");
        assertEquals(302, page.statusCode());
        assertTrue(page.headers().firstValue("Location").orElseThrow().endsWith("/login.html"));
        assertEquals(401, browser.get(ERRORED).statusCode());
        assertEquals("Log in first", message(browser.get("/api/v1/auth/me")));
        assertEquals(302, browser.get("/actuator/metrics").statusCode());
        for (String open : new String[] {"/register.html", "/auth.js", "/common.js", "/style.css", "/actuator/health"}) {
            assertEquals(200, browser.get(open).statusCode(), open);
        }
    }

    @Test
    void testRegisterLoginLogout() throws Exception {
        HttpResponse<String> created = browser.register("Asha@Example.com", TestBrowser.PASSWORD);
        assertEquals(201, created.statusCode());
        assertFalse(created.body().toLowerCase().contains("password"));
        assertEquals(409, browser.register("asha@example.com", TestBrowser.PASSWORD).statusCode());

        assertEquals(204, browser.logIn("asha@example.com", TestBrowser.PASSWORD).statusCode());
        assertNotNull(browser.cookie("JSESSIONID"));
        assertEquals("asha@example.com", JsonPath.read(browser.get("/api/v1/auth/me").body(), "$.email"));
        assertEquals(200, browser.get("/").statusCode());

        assertEquals(204, browser.post("/logout", "text/plain", "").statusCode());
        assertEquals(401, browser.get("/api/v1/auth/me").statusCode());
        assertNull(browser.cookie("JSESSIONID"));
    }

    @Test
    void testRegister_ChecksTheInput() throws Exception {
        HttpResponse<String> response = browser.register("not an address", "short");
        assertEquals(400, response.statusCode());
        assertEquals("Enter a valid email address; The password needs at least 8 characters", message(response));
        assertEquals(0, users.count());
    }

    @Test
    void testWrongPassword_SameAnswerAsUnknownAddress() throws Exception {
        browser.register("asha@example.com", TestBrowser.PASSWORD);
        HttpResponse<String> wrong = browser.logIn("asha@example.com", "wrong password");
        HttpResponse<String> unknown = browser.logIn("nobody@example.com", "wrong password");
        assertEquals(401, wrong.statusCode());
        assertEquals(401, unknown.statusCode());
        assertEquals(message(wrong), message(unknown));
    }

    @Test
    void testTooManyWrongPasswords() throws Exception {
        browser.register("guess@example.com", TestBrowser.PASSWORD);
        for (int i = 0; i < 4; i++) {
            assertEquals(401, browser.logIn("guess@example.com", "wrong password").statusCode());
        }
        assertEquals(429, browser.logIn("guess@example.com", "wrong password").statusCode());
        // now even the right password has to wait
        assertEquals(429, browser.logIn("guess@example.com", TestBrowser.PASSWORD).statusCode());
        assertEquals(401, browser.get("/api/v1/auth/me").statusCode());
    }

    @Test
    void testCsrfTokenIsNeeded() throws Exception {
        TestBrowser otherWebsite = new TestBrowser(port, Redirect.NEVER);
        assertEquals(403, otherWebsite.register("asha@example.com", TestBrowser.PASSWORD).statusCode());
        assertEquals(0, users.count());
    }

    @Test
    void testEveryoneSeesOnlyTheirOwnHistory() throws Exception {
        TestBrowser asha = TestBrowser.loggedIn(port, "asha@example.com");
        TestBrowser ravi = TestBrowser.loggedIn(port, "ravi@example.com");
        assertEquals(200, asha.post("/api/v1/quantities/add", "application/json", BODY).statusCode());
        assertEquals("1", asha.get("/api/v1/quantities/count/ADD").body());
        assertEquals("0", ravi.get("/api/v1/quantities/count/ADD").body());
        assertEquals("[]", ravi.get("/api/v1/quantities/history/operation/ADD").body());
    }

    @Test
    void testGoogleButton_SendsToGoogle() throws Exception {
        assertEquals("{\"google\":true}", browser.get("/api/v1/auth/options").body());
        HttpResponse<String> response = browser.get("/oauth2/authorization/google");
        assertEquals(302, response.statusCode());
        String location = response.headers().firstValue("Location").orElseThrow();
        assertTrue(location.startsWith("https://accounts.google.com/"), location);
        assertTrue(location.contains("client_id=test-id"));
        assertTrue(location.contains("/login/oauth2/code/google"));
        assertFalse(location.contains("test-secret"));
    }

    @Test
    void testGoogleAnswerWithoutAValidState_IsRefused() throws Exception {
        HttpResponse<String> response = browser.get("/login/oauth2/code/google?code=made-up&state=made-up");
        assertEquals(302, response.statusCode());
        assertTrue(response.headers().firstValue("Location").orElseThrow().endsWith("/login.html?error=google"));
        assertEquals(401, browser.get("/api/v1/auth/me").statusCode());
    }
}
