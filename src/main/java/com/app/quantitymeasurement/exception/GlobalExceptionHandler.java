package com.app.quantitymeasurement.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Gives every error the same JSON shape.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String MEASUREMENT_ERROR = "Quantity Measurement Error";

    // the body of an error answer
    public record ErrorBody(LocalDateTime timestamp, int status, String error, String message, String path) {
    }

    @ExceptionHandler(QuantityMeasurementException.class)
    public ResponseEntity<ErrorBody> handleMeasurement(QuantityMeasurementException e, HttpServletRequest request) {
        return answer(HttpStatus.BAD_REQUEST, MEASUREMENT_ERROR, e.getMessage(), request);
    }

    @ExceptionHandler(AccountException.class)
    public ResponseEntity<ErrorBody> handleAccount(AccountException e, HttpServletRequest request) {
        return answer(e.getStatus(), "Account Error", e.getMessage(), request);
    }

    // a wrong password, sent here by SecurityConfig
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorBody> handleWrongPassword(BadCredentialsException e, HttpServletRequest request) {
        return answer(HttpStatus.UNAUTHORIZED, "Unauthorized", e.getMessage(), request);
    }

    @ExceptionHandler(TooManyAttemptsException.class)
    public ResponseEntity<ErrorBody> handleTooMany(TooManyAttemptsException e, HttpServletRequest request) {
        return answer(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", e.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorBody> handleNoLogin(AuthenticationException e, HttpServletRequest request) {
        return answer(HttpStatus.UNAUTHORIZED, "Unauthorized", "Log in first", request);
    }

    // most often a missing or old CSRF token
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorBody> handleDenied(AccessDeniedException e, HttpServletRequest request) {
        return answer(HttpStatus.FORBIDDEN, "Forbidden", "This request is not allowed. Reload the page and try again.",
                request);
    }

    // the request body did not pass the checks in the DTO classes
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorBody> handleValidation(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .distinct()
                .sorted()
                .collect(Collectors.joining("; "));
        return answer(HttpStatus.BAD_REQUEST, MEASUREMENT_ERROR, message, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorBody> handleUnreadable(HttpMessageNotReadableException e, HttpServletRequest request) {
        return answer(HttpStatus.BAD_REQUEST, "Bad Request", "The request body is missing or is not valid JSON", request);
    }

    // for example /count/MULTIPLY
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorBody> handleWrongValue(
            MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        String message = "'" + e.getValue() + "' is not a valid " + e.getName();
        return answer(HttpStatus.BAD_REQUEST, "Bad Request", message, request);
    }

    // the assignment asks for status 500 when dividing by zero
    @ExceptionHandler(ArithmeticException.class)
    public ResponseEntity<ErrorBody> handleArithmetic(ArithmeticException e, HttpServletRequest request) {
        return answer(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", e.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleOther(Exception e, HttpServletRequest request) {
        // Spring's own errors, such as 404 and 405, already know their status
        if (e instanceof ErrorResponse known) {
            HttpStatusCode status = known.getStatusCode();
            HttpStatus named = HttpStatus.resolve(status.value());
            return answer(status, named == null ? "Error" : named.getReasonPhrase(),
                    known.getBody().getDetail(), request);
        }
        logger.error("Unexpected error at {}", request.getRequestURI(), e);
        return answer(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", "Something went wrong", request);
    }

    private static ResponseEntity<ErrorBody> answer(
            HttpStatusCode status, String error, String message, HttpServletRequest request) {
        ErrorBody body = new ErrorBody(LocalDateTime.now(), status.value(), error, message, request.getRequestURI());
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
