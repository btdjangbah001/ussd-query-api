package com.assessment.ussd.api.ussdqueryapi.service;

import com.assessment.ussd.api.ussdqueryapi.dto.CallDetailRecordResponse;
import com.assessment.ussd.api.ussdqueryapi.dto.SearchRequest;
import com.assessment.ussd.api.ussdqueryapi.repository.CallDetailRecordProjection;
import com.assessment.ussd.api.ussdqueryapi.repository.CallDetailRecordRepository;
import com.assessment.ussd.api.ussdqueryapi.repository.RecordSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CallDetailRecordService {

    private final CallDetailRecordRepository repository;

    public List<CallDetailRecordResponse> searchRecords(SearchRequest request) {
        if (request.getRecordDateStart().isAfter(request.getRecordDateEnd())) {
            throw new IllegalArgumentException("record_date_start must be less than or equal to record_date_end");
        }

        List<CallDetailRecordProjection> records = repository.findBy(
                RecordSpecification.createSpecification(request),
                query -> query.as(CallDetailRecordProjection.class).all()
        );

        return records.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private CallDetailRecordResponse convertToResponse(CallDetailRecordProjection entity) {
        return CallDetailRecordResponse.builder()
                .recordDate(entity.getRecordDate().toString())
                .msisdn(entity.getMsisdn() != null ? entity.getMsisdn() : "")
                .imsi(entity.getImsi() != null ? entity.getImsi() : "")
                .build();
    }
}
