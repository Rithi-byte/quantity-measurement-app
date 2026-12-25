package com.app.quantitymeasurement.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.app.quantitymeasurement.config.SecurityConfig;
import com.app.quantitymeasurement.exception.QuantityMeasurementException;
import com.app.quantitymeasurement.model.OperationType;
import com.app.quantitymeasurement.model.QuantityDTO;
import com.app.quantitymeasurement.model.QuantityDTO.LengthUnit;
import com.app.quantitymeasurement.model.QuantityMeasurementDTO;
import com.app.quantitymeasurement.service.AccountService;
import com.app.quantitymeasurement.service.GoogleUserService;
import com.app.quantitymeasurement.service.IQuantityMeasurementService;
import com.app.quantitymeasurement.service.LoginAttempts;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

// Starts only the web layer. The service is a mock.
@WebMvcTest(QuantityMeasurementController.class)
@Import({SecurityConfig.class, LoginAttempts.class})
@WithMockUser("asha@example.com")
class QuantityMeasurementControllerTest {

    private static final String URL = "/api/v1/quantities";
    private static final String BODY = """
            {
              "thisQuantityDTO": {"value": 1.0, "unit": "FEET", "measurementType": "LengthUnit"},
              "thatQuantityDTO": {"value": 12.0, "unit": "INCHES", "measurementType": "LengthUnit"}
            }""";

    private final QuantityDTO foot = new QuantityDTO(1.0, LengthUnit.FEET);
    private final QuantityDTO inches = new QuantityDTO(12.0, LengthUnit.INCHES);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IQuantityMeasurementService service;

    @MockitoBean
    private AccountService accounts;

    @MockitoBean
    private GoogleUserService googleUsers;

    private ResultActions send(String path, String body) throws Exception {
        return mockMvc.perform(post(URL + path).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static QuantityMeasurementDTO answer(double value) {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.setResultValue(value);
        return dto;
    }

    private void assertRejected(String body, String message) throws Exception {
        send("/add", body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Quantity Measurement Error"))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.path").value(URL + "/add"));
        verifyNoInteractions(service);
    }

    @Test
    void testMockMvc_ComparisonTest() throws Exception {
        QuantityMeasurementDTO equal = new QuantityMeasurementDTO();
        equal.setResultString("true");
        when(service.compare(foot, inches)).thenReturn(equal);
        send("/compare", BODY)
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.resultString").value("true"))
                .andExpect(jsonPath("$.error").value(false));
    }

    @Test
    void testConvert() throws Exception {
        when(service.convert(foot, inches)).thenReturn(answer(12.0));
        send("/convert", BODY).andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(12.0));
    }

    @Test
    void testAddAndSubtract_WithoutTargetUnit() throws Exception {
        when(service.add(foot, inches, null)).thenReturn(answer(2.0));
        when(service.subtract(foot, inches, null)).thenReturn(answer(0.0));
        send("/add", BODY).andExpect(jsonPath("$.resultValue").value(2.0));
        send("/subtract", BODY).andExpect(jsonPath("$.resultValue").value(0.0));
    }

    @Test
    void testRequestQueryParameter_Extraction() throws Exception {
        send("/add?targetUnit=YARDS", BODY).andExpect(status().isOk());
        verify(service).add(foot, inches, "YARDS");
        send("/subtract?targetUnit=INCHES", BODY).andExpect(status().isOk());
        verify(service).subtract(foot, inches, "INCHES");
    }

    @Test
    void testDivide() throws Exception {
        when(service.divide(foot, inches)).thenReturn(answer(1.0));
        send("/divide", BODY).andExpect(status().isOk()).andExpect(jsonPath("$.resultValue").value(1.0));
    }

    @Test
    void testHistory() throws Exception {
        when(service.getHistoryByOperation(OperationType.ADD)).thenReturn(List.of(answer(2.0)));
        when(service.getHistoryByMeasurementType("LengthUnit")).thenReturn(List.of(answer(1.0), answer(2.0)));
        when(service.getErrorHistory()).thenReturn(List.of());
        mockMvc.perform(get(URL + "/history/operation/ADD")).andExpect(jsonPath("$[0].resultValue").value(2.0));
        mockMvc.perform(get(URL + "/history/type/LengthUnit")).andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get(URL + "/history/errored")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testRequestPathVariable_Extraction() throws Exception {
        when(service.getOperationCount(OperationType.COMPARE)).thenReturn(5L);
        mockMvc.perform(get(URL + "/count/COMPARE")).andExpect(status().isOk()).andExpect(content().string("5"));
    }

    @Test
    void testUnknownOperation_Returns400() throws Exception {
        mockMvc.perform(get(URL + "/count/MULTIPLY"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("'MULTIPLY' is not a valid operation"));
    }

    @Test
    void testInvalidUnit_Returns400() throws Exception {
        assertRejected(BODY.replace("FEET", "FOOT"), "Unit must be valid for the specified measurement type");
    }

    @Test
    void testInvalidMeasurementType_Returns400() throws Exception {
        assertRejected(BODY.replaceFirst("LengthUnit", "TimeUnit"),
                "Measurement type must be one of LengthUnit|WeightUnit|VolumeUnit|TemperatureUnit");
    }

    @Test
    void testMissingValues_Returns400() throws Exception {
        assertRejected(BODY.replace("\"value\": 1.0, ", ""), "Value is required");
        assertRejected("{}", "thatQuantityDTO is required; thisQuantityDTO is required");
    }

    @Test
    void testValueNotFinite_Returns400() throws Exception {
        assertRejected(BODY.replace("1.0", "\"NaN\""), "Value must be a finite number");
    }

    @Test
    void testBrokenJson_Returns400() throws Exception {
        send("/add", "{ not json").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The request body is missing or is not valid JSON"));
    }

    @Test
    void testServiceError_Returns400() throws Exception {
        when(service.add(any(), any(), eq(null))).thenThrow(new QuantityMeasurementException("add Error: no"));
        send("/add", BODY).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("add Error: no"));
    }

    @Test
    void testExceptionHandling_UnexpectedErrorHidesDetails() throws Exception {
        when(service.compare(any(), any())).thenThrow(new IllegalStateException("table xyz is broken"));
        send("/compare", BODY).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong"));
    }

    @Test
    void testHttpStatusCodes_FromSpring() throws Exception {
        mockMvc.perform(get(URL + "/count")).andExpect(status().isNotFound());
        mockMvc.perform(get(URL + "/add")).andExpect(status().isMethodNotAllowed());
        mockMvc.perform(post(URL + "/add").with(csrf()).contentType(MediaType.TEXT_PLAIN).content(BODY))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    void testContentNegotiation_XmlIsNotOffered() throws Exception {
        when(service.compare(foot, inches)).thenReturn(answer(0.0));
        mockMvc.perform(post(URL + "/compare").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(BODY)
                .accept(MediaType.APPLICATION_XML)).andExpect(status().isNotAcceptable());
    }

    @Test
    @WithAnonymousUser
    void testWithoutLogin_IsRefused() throws Exception {
        send("/add", BODY)
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Log in first"));
        mockMvc.perform(get(URL + "/history/errored")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void testWithoutCsrfToken_IsRefused() throws Exception {
        mockMvc.perform(post(URL + "/add").contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        verifyNoInteractions(service);
    }
}
