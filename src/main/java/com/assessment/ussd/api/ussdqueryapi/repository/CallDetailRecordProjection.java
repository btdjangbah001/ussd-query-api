package com.assessment.ussd.api.ussdqueryapi.repository;

import java.time.LocalDateTime;

public interface CallDetailRecordProjection {
    LocalDateTime getRecordDate();

    String getMsisdn();

    String getImsi();
}

