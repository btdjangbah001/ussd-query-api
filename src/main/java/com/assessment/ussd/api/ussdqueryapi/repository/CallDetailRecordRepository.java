package com.assessment.ussd.api.ussdqueryapi.repository;

import com.assessment.ussd.api.ussdqueryapi.domain.CallDetailRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CallDetailRecordRepository extends
        JpaRepository<CallDetailRecord, Long>,
        JpaSpecificationExecutor<CallDetailRecord> {
}


