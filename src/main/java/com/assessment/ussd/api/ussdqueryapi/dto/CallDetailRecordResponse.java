package com.assessment.ussd.api.ussdqueryapi.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CallDetailRecordResponse {
    private String recordDate;
    private String msisdn;
    private String imsi;
}
