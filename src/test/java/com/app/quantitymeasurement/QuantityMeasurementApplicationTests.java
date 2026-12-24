package com.app.quantitymeasurement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.model.QuantityMeasurementEntity;
import com.app.quantitymeasurement.repository.QuantityMeasurementRepository;
import com.app.quantitymeasurement.unit.IMeasurable;
import com.app.quantitymeasurement.unit.LengthUnit;
import com.app.quantitymeasurement.unit.TemperatureUnit;
import com.app.quantitymeasurement.unit.VolumeUnit;
import com.app.quantitymeasurement.unit.WeightUnit;
import com.jayway.jsonpath.JsonPath;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

// Starts the whole application on a free port, with H2 in place of MySQL, and sends real requests to it.
@ActiveProfiles("h2")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class QuantityMeasurementApplicationTests {

    private static final String QUANTITIES = "/api/v1/quantities";

    private final HttpClient client =
            HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    @LocalServerPort
    private int port;

    @Autowired
    private QuantityMeasurementRepository repository;

    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void emptyTheTable() {
        repository.deleteAll();
    }

    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .header("Accept", "text/html, application/json")
                .build();
        return client.send(request, BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String operation, String first, String second) throws Exception {
        String body = "{\"thisQuantityDTO\": " + first + ", \"thatQuantityDTO\": " + second + "}";
        HttpRequest request = HttpRequest
                .newBuilder(URI.create("http://localhost:" + port + QUANTITIES + "/" + operation))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(body))
                .build();
        return client.send(request, BodyHandlers.ofString());
    }

    private static String quantity(double value, String unit, String type) {
        return "{\"value\": " + value + ", \"unit\": \"" + unit + "\", \"measurementType\": \"" + type + "\"}";
    }

    private static String feet(double value) {
        return quantity(value, "FEET", "LengthUnit");
    }

    private static String inches(double value) {
        return quantity(value, "INCHES", "LengthUnit");
    }

    private static void assertJson(Object expected, HttpResponse<String> response, String path) {
        assertEquals(expected, JsonPath.<Object>read(response.body(), path));
    }

    @Test
    void testRestEndpointCompareQuantities() throws Exception {
        HttpResponse<String> response = post("compare", feet(1.0), inches(12.0));
        assertEquals(200, response.statusCode());
        assertJson("compare", response, "$.operation");
        assertJson("true", response, "$.resultString");
    }

    @Test
    void testRestEndpointConvertQuantities() throws Exception {
        HttpResponse<String> response = post("convert", feet(1.0), inches(0.0));
        assertJson(12.0, response, "$.resultValue");
        assertJson("INCHES", response, "$.resultUnit");
    }

    @Test
    void testRestEndpointAddQuantities() throws Exception {
        assertJson(2.0, post("add", feet(1.0), inches(12.0)), "$.resultValue");
        assertJson(24.0, post("add?targetUnit=INCHES", feet(1.0), inches(12.0)), "$.resultValue");
    }

    @Test
    void testRestEndpointSubtractAndDivide() throws Exception {
        assertJson(9.5, post("subtract", feet(10.0), inches(6.0)), "$.resultValue");
        assertJson(20.0, post("divide", feet(10.0), inches(6.0)), "$.resultValue");
    }

    @Test
    void testHttpStatusCodes_ClientErrors() throws Exception {
        HttpResponse<String> crossCategory = post("add", feet(1.0), quantity(1.0, "KILOGRAM", "WeightUnit"));
        assertEquals(400, crossCategory.statusCode());
        assertJson("add Error: Cannot perform arithmetic between different measurement categories:"
                + " LengthUnit and WeightUnit", crossCategory, "$.message");
        assertEquals(400, post("add", quantity(1.0, "FOOT", "LengthUnit"), inches(1.0)).statusCode());
        String celsius = quantity(100.0, "CELSIUS", "TemperatureUnit");
        assertEquals(400, post("add", celsius, celsius).statusCode());
    }

    @Test
    void testHttpStatusCodes_ServerErrors() throws Exception {
        HttpResponse<String> response = post("divide", feet(1.0), inches(0.0));
        assertEquals(500, response.statusCode());
        assertJson("Internal Server Error", response, "$.error");
        assertJson("Divide by zero", response, "$.message");
    }

    @Test
    void testIntegrationTest_MultipleOperations() throws Exception {
        post("compare", feet(1.0), inches(12.0));
        post("add", feet(1.0), inches(12.0));
        post("add", feet(1.0), quantity(1.0, "KILOGRAM", "WeightUnit"));
        post("divide", feet(1.0), inches(0.0));

        assertJson(2, get(QUANTITIES + "/history/operation/ADD"), "$.length()");
        assertJson(4, get(QUANTITIES + "/history/type/LengthUnit"), "$.length()");
        assertJson(2, get(QUANTITIES + "/history/errored"), "$.length()");
        assertEquals("1", get(QUANTITIES + "/count/ADD").body());
        assertEquals(4, repository.count());
    }

    @Test
    void testTransactionalRollback() throws Exception {
        assertThrows(IllegalStateException.class, () -> transaction.executeWithoutResult(status -> {
            QuantityMeasurementEntity record = new QuantityMeasurementEntity();
            record.setOperation("ADD");
            record.setThisUnit("FEET");
            record.setThisMeasurementType("LengthUnit");
            record.setThatUnit("FEET");
            record.setThatMeasurementType("LengthUnit");
            repository.saveAndFlush(record);
            throw new IllegalStateException("something failed after saving");
        }));
        assertEquals(0, repository.count());
    }

    @Test
    void testWebPageLoads() throws Exception {
        HttpResponse<String> page = get("/");
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("<title>Quantity Measurement</title>"));
        assertEquals(200, get("/style.css").statusCode());
        assertEquals(200, get("/app.js").statusCode());
    }

    @Test
    void testWebPage_KnowsEveryUnit() throws Exception {
        String script = get("/app.js").body();
        for (IMeasurable[] units : new IMeasurable[][] {
            LengthUnit.values(), WeightUnit.values(), VolumeUnit.values(), TemperatureUnit.values()
        }) {
            for (IMeasurable unit : units) {
                assertTrue(script.contains(unit.getUnitName() + ": ["), unit.getUnitName());
            }
        }
    }

    @Test
    void testSwaggerUILoads() throws Exception {
        HttpResponse<String> response = get("/swagger-ui.html");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("Swagger UI"));
    }

    @Test
    void testOpenAPIDocumentation() throws Exception {
        HttpResponse<String> response = get("/api-docs");
        assertEquals(200, response.statusCode());
        assertJson(9, response, "$.paths.length()");
        assertJson("Add two quantities", response, "$.paths['/api/v1/quantities/add'].post.summary");
    }

    @Test
    void testH2ConsoleLaunches() throws Exception {
        HttpResponse<String> response = get("/h2-console");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("H2 Console"));
    }

    @Test
    void testActuatorEndpoints() throws Exception {
        assertJson("UP", get("/actuator/health"), "$.status");
        assertEquals(200, get("/actuator/metrics").statusCode());
    }
}
