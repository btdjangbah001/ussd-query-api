package com.assessment.ussd.api.ussdqueryapi.controller;

import com.assessment.ussd.api.ussdqueryapi.dto.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidationError(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiErrorResponse.FieldErrorDetail> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::toFieldError)
                .toList();

        return buildBadRequestResponse("Validation failed", request.getRequestURI(), fieldErrors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MissingServletRequestParameterException.class,
            BindException.class,
            ConstraintViolationException.class,
            IllegalArgumentException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(Exception ex, HttpServletRequest request) {
        String message = resolveBadRequestMessage(ex);

        return buildBadRequestResponse(message, request.getRequestURI(), List.of());
    }

    private String resolveBadRequestMessage(Exception ex) {
        if (!(ex instanceof HttpMessageNotReadableException readableException)) {
            return ex.getMessage();
        }

        String readableMessage = buildExceptionMessageChain(readableException);
        if (containsAny(readableMessage, "record_date_start", "recordDateStart")) {
            return "Invalid value for 'record_date_start'. Expected format: yyyy-MM-dd HH:mm:ss.";
        }

        if (containsAny(readableMessage, "record_date_end", "recordDateEnd")) {
            return "Invalid value for 'record_date_end'. Expected format: yyyy-MM-dd HH:mm:ss.";
        }

        return "Invalid request body. Ensure JSON is valid and includes required fields.";
    }

    private String buildExceptionMessageChain(Throwable throwable) {
        StringBuilder messages = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            if (current.getMessage() != null) {
                messages.append(current.getMessage()).append(" ");
            }
            current = current.getCause();
        }
        return messages.toString();
    }

    private boolean containsAny(String source, String... probes) {
        for (String probe : probes) {
            if (source.contains(probe)) {
                return true;
            }
        }
        return false;
    }

    private ApiErrorResponse buildBadRequestResponse(String message, String path, List<ApiErrorResponse.FieldErrorDetail> fieldErrors) {
        return new ApiErrorResponse(
                OffsetDateTime.now().toString(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                path,
                fieldErrors
        );
    }

    private ApiErrorResponse.FieldErrorDetail toFieldError(FieldError error) {
        return new ApiErrorResponse.FieldErrorDetail(error.getField(), error.getDefaultMessage());
    }
}

