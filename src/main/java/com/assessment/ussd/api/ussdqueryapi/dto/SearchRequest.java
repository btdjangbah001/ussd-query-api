package com.assessment.ussd.api.ussdqueryapi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SearchRequest {
    @NotNull(message = "record_date_start is required")
    @JsonProperty("record_date_start")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordDateStart;

    @NotNull(message = "record_date_end is required")
    @JsonProperty("record_date_end")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordDateEnd;

    private String msisdn;
    private String imsi;
}

