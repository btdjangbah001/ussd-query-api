package com.assessment.ussd.api.ussdqueryapi.controller;

import com.assessment.ussd.api.ussdqueryapi.dto.CallDetailRecordResponse;
import com.assessment.ussd.api.ussdqueryapi.dto.SearchRequest;
import com.assessment.ussd.api.ussdqueryapi.service.CallDetailRecordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ussd")
@RequiredArgsConstructor
public class UssdQueryController {

    private final CallDetailRecordService recordService;

    @PostMapping("/query")
    public List<CallDetailRecordResponse> queryRecords(@Valid @RequestBody SearchRequest request) {
        return recordService.searchRecords(request);
    }
}
