package com.assessment.ussd.api.ussdqueryapi.controller;

import com.assessment.ussd.api.ussdqueryapi.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void shouldMapValidationErrorsToApiErrorResponse() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(
                new FieldError("searchRequest", "recordDateStart", "record_date_start is required"),
                new FieldError("searchRequest", "recordDateEnd", "record_date_end is required")
        ));
        when(request.getRequestURI()).thenReturn("/api/ussd/query");

        ApiErrorResponse response = handler.handleValidationError(ex, request);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.error()).isEqualTo("Bad Request");
        assertThat(response.message()).isEqualTo("Validation failed");
        assertThat(response.path()).isEqualTo("/api/ussd/query");
        assertThat(response.fieldErrors())
                .extracting(ApiErrorResponse.FieldErrorDetail::field)
                .containsExactly("recordDateStart", "recordDateEnd");
    }

    @Test
    void shouldReturnCustomMessageForInvalidStartDateDeserialization() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/ussd/query");

        Exception cause = new IllegalArgumentException("Cannot deserialize value for recordDateStart");
        HttpInputMessage inputMessage = mock(HttpInputMessage.class);
        HttpMessageNotReadableException ex = new HttpMessageNotReadableException("JSON parse error", cause, inputMessage);

        ApiErrorResponse response = handler.handleBadRequest(ex, request);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.message())
                .isEqualTo("Invalid value for 'record_date_start'. Expected format: yyyy-MM-dd HH:mm:ss.");
        assertThat(response.fieldErrors()).isEmpty();
    }

    @Test
    void shouldReturnExceptionMessageForGenericBadRequest() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/api/ussd/query");

        IllegalArgumentException ex = new IllegalArgumentException("record_date_start must be less than or equal to record_date_end");

        ApiErrorResponse response = handler.handleBadRequest(ex, request);

        assertThat(response.status()).isEqualTo(400);
        assertThat(response.message()).isEqualTo("record_date_start must be less than or equal to record_date_end");
        assertThat(response.path()).isEqualTo("/api/ussd/query");
    }
}


