package com.assessment.ussd.api.ussdqueryapi.dto;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SearchRequestJsonValidationTest {

    private ObjectMapper objectMapper;
    private Validator validator;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void shouldDeserializeValidDateTimeFormat() throws Exception {
        SearchRequest request = objectMapper.readValue("""
                {
                  "record_date_start": "2026-01-01 00:00:00",
                  "record_date_end": "2026-01-31 23:59:59"
                }
                """, SearchRequest.class);

        assertThat(request.getRecordDateStart()).isEqualTo(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        assertThat(request.getRecordDateEnd()).isEqualTo(LocalDateTime.of(2026, 1, 31, 23, 59, 59));
    }

    @Test
    void shouldFailDeserializationForInvalidDateTimeFormat() {
        assertThatThrownBy(() -> objectMapper.readValue("""
                        {
                          "record_date_start": "2026-01-01",
                          "record_date_end": "2026-01-31 23:59:59"
                        }
                        """, SearchRequest.class))
                .isInstanceOf(JsonProcessingException.class)
                .hasMessageContaining("record_date_start");
    }

    @Test
    void shouldReportValidationErrorsWhenRequiredFieldsAreMissing() {
        SearchRequest request = new SearchRequest();

        var violations = validator.validate(request);

        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrder("record_date_start is required", "record_date_end is required");
    }
}

