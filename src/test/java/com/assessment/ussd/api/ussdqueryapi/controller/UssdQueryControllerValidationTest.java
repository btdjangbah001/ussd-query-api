package com.assessment.ussd.api.ussdqueryapi.controller;

import com.assessment.ussd.api.ussdqueryapi.dto.CallDetailRecordResponse;
import com.assessment.ussd.api.ussdqueryapi.service.CallDetailRecordService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class UssdQueryControllerValidationTest {

    private MockMvc mockMvc;
    private CallDetailRecordService service;

    @BeforeEach
    void setUp() {
        service = mock(CallDetailRecordService.class);

        UssdQueryController controller = new UssdQueryController(service);
        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnRecordsForValidRequest() throws Exception {
        when(service.searchRecords(any())).thenReturn(List.of(
                CallDetailRecordResponse.builder()
                        .recordDate("2026-01-15T14:30:45")
                        .msisdn("1234567890")
                        .imsi("310410123456789")
                        .build()
        ));

        mockMvc.perform(post("/api/ussd/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "record_date_start": "2026-01-01 00:00:00",
                                  "record_date_end": "2026-01-31 23:59:59",
                                  "msisdn": "1234567890",
                                  "imsi": "310410123456789"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].recordDate").value("2026-01-15T14:30:45"))
                .andExpect(jsonPath("$[0].msisdn").value("1234567890"))
                .andExpect(jsonPath("$[0].imsi").value("310410123456789"));
    }

    @Test
    void shouldReturnValidationErrorsWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/ussd/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/ussd/query"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(2))
                .andExpect(jsonPath("$.fieldErrors[?(@.field=='recordDateStart')].message")
                        .value(org.hamcrest.Matchers.hasItem("record_date_start is required")))
                .andExpect(jsonPath("$.fieldErrors[?(@.field=='recordDateEnd')].message")
                        .value(org.hamcrest.Matchers.hasItem("record_date_end is required")));
    }

    @Test
    void shouldReturnCustomMessageForInvalidStartDateFormat() throws Exception {
        mockMvc.perform(post("/api/ussd/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "record_date_start": "2026-01-01",
                                  "record_date_end": "2026-01-31 23:59:59"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for 'record_date_start'. Expected format: yyyy-MM-dd HH:mm:ss."));
    }

    @Test
    void shouldReturnCustomMessageForInvalidEndDateFormat() throws Exception {
        mockMvc.perform(post("/api/ussd/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "record_date_start": "2026-01-01 00:00:00",
                                  "record_date_end": "2026-01-31"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Invalid value for 'record_date_end'. Expected format: yyyy-MM-dd HH:mm:ss."));
    }

    @Test
    void shouldReturnBadRequestWhenStartDateIsAfterEndDate() throws Exception {
        when(service.searchRecords(any()))
                .thenThrow(new IllegalArgumentException("record_date_start must be less than or equal to record_date_end"));

        mockMvc.perform(post("/api/ussd/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "record_date_start": "2026-01-31 23:59:59",
                                  "record_date_end": "2026-01-01 00:00:00"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("record_date_start must be less than or equal to record_date_end"))
                .andExpect(jsonPath("$.fieldErrors.length()").value(0));
    }
}

