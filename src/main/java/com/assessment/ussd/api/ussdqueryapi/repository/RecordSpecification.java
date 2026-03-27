package com.assessment.ussd.api.ussdqueryapi.repository;

import com.assessment.ussd.api.ussdqueryapi.domain.CallDetailRecord;
import com.assessment.ussd.api.ussdqueryapi.dto.SearchRequest;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class RecordSpecification {

    public static Specification<CallDetailRecord> createSpecification(SearchRequest request) {
        return (root, query, cb) -> {
            LocalDateTime start = request.getRecordDateStart();
            LocalDateTime end = request.getRecordDateEnd();

            var predicate = cb.between(root.get("recordDate"), start, end);

            if (request.getMsisdn() != null && !request.getMsisdn().isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("msisdn"), request.getMsisdn()));
            }

            if (request.getImsi() != null && !request.getImsi().isEmpty()) {
                predicate = cb.and(predicate, cb.equal(root.get("imsi"), request.getImsi()));
            }

            return predicate;
        };
    }
}
