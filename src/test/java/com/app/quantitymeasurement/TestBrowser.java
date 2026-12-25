package com.app.quantitymeasurement;

import java.net.CookieManager;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;

// Behaves like one browser: keeps cookies, and sends the CSRF token back.
class TestBrowser {

    static final String PASSWORD = "correct horse";

    private final CookieManager cookies = new CookieManager();
    private final HttpClient client;
    private final String server;

    TestBrowser(int port, HttpClient.Redirect redirect) {
        server = "http://localhost:" + port;
        client = HttpClient.newBuilder().cookieHandler(cookies).followRedirects(redirect).build();
    }

    /** A browser in which this person has registered and logged in. */
    static TestBrowser loggedIn(int port, String email) throws Exception {
        TestBrowser browser = new TestBrowser(port, HttpClient.Redirect.NORMAL);
        browser.get("/login.html");
        browser.register(email, PASSWORD);
        if (browser.logIn(email, PASSWORD).statusCode() != 204) {
            throw new IllegalStateException("could not log in as " + email);
        }
        // a login changes the token
        browser.get("/");
        return browser;
    }

    String cookie(String name) {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals(name))
                .map(HttpCookie::getValue)
                .findFirst().orElse(null);
    }

    HttpResponse<String> get(String path) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create(server + path))
                .header("Accept", "text/html, application/json").build(), BodyHandlers.ofString());
    }

    HttpResponse<String> post(String path, String contentType, String body) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(server + path))
                .header("Content-Type", contentType)
                .POST(BodyPublishers.ofString(body));
        String token = cookie("XSRF-TOKEN");
        if (token != null) {
            request.header("X-XSRF-TOKEN", token);
        }
        return client.send(request.build(), BodyHandlers.ofString());
    }

    HttpResponse<String> register(String email, String password) throws Exception {
        return post("/api/v1/auth/register", "application/json",
                "{\"name\": \"Asha\", \"email\": \"" + email + "\", \"password\": \"" + password + "\"}");
    }

    HttpResponse<String> logIn(String email, String password) throws Exception {
        return post("/login", "application/x-www-form-urlencoded",
                "username=" + URLEncoder.encode(email, StandardCharsets.UTF_8)
                        + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8));
    }
}
