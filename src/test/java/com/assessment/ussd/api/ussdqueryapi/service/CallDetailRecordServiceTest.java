package com.assessment.ussd.api.ussdqueryapi.service;

import com.assessment.ussd.api.ussdqueryapi.domain.CallDetailRecord;
import com.assessment.ussd.api.ussdqueryapi.dto.CallDetailRecordResponse;
import com.assessment.ussd.api.ussdqueryapi.dto.SearchRequest;
import com.assessment.ussd.api.ussdqueryapi.repository.CallDetailRecordProjection;
import com.assessment.ussd.api.ussdqueryapi.repository.CallDetailRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class CallDetailRecordServiceTest {

    private CallDetailRecordRepository repository;
    private CallDetailRecordService service;

    @BeforeEach
    void setUp() {
        repository = mock(CallDetailRecordRepository.class);
        service = new CallDetailRecordService(repository);
    }

    @Test
    void shouldThrowWhenStartDateIsAfterEndDate() {
        SearchRequest request = new SearchRequest();
        request.setRecordDateStart(LocalDateTime.of(2026, 1, 31, 23, 59, 59));
        request.setRecordDateEnd(LocalDateTime.of(2026, 1, 1, 0, 0, 0));

        assertThatThrownBy(() -> service.searchRecords(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("record_date_start must be less than or equal to record_date_end");

        verifyNoInteractions(repository);
    }

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void shouldUseProjectionAndMapResponseFields() {
        SearchRequest request = new SearchRequest();
        request.setRecordDateStart(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        request.setRecordDateEnd(LocalDateTime.of(2026, 1, 31, 23, 59, 59));

        CallDetailRecordProjection projection = mock(CallDetailRecordProjection.class);
        when(projection.getRecordDate()).thenReturn(LocalDateTime.of(2026, 1, 15, 14, 30, 45));
        when(projection.getMsisdn()).thenReturn("1234567890");
        when(projection.getImsi()).thenReturn("310410123456789");

        JpaSpecificationExecutor.SpecificationFluentQuery fetchableQuery =
                mock(JpaSpecificationExecutor.SpecificationFluentQuery.class);
        JpaSpecificationExecutor.SpecificationFluentQuery projectedQuery =
                mock(JpaSpecificationExecutor.SpecificationFluentQuery.class);
        when(fetchableQuery.as(CallDetailRecordProjection.class)).thenReturn(projectedQuery);
        when(projectedQuery.all()).thenReturn(List.of(projection));

        when(repository.findBy(
                (Specification<CallDetailRecord>) any(Specification.class),
                any(Function.class)
        ))
                .thenAnswer(invocation -> {
                    Function<JpaSpecificationExecutor.SpecificationFluentQuery<CallDetailRecord>, List<CallDetailRecordProjection>> queryFunction =
                            invocation.getArgument(1);
                    return queryFunction.apply(fetchableQuery);
                });

        List<CallDetailRecordResponse> response = service.searchRecords(request);

        verify(fetchableQuery).as(CallDetailRecordProjection.class);
        verify(projectedQuery).all();
        assertThat(response)
                .hasSize(1)
                .first()
                .satisfies(record -> {
                    assertThat(record.getRecordDate()).isEqualTo("2026-01-15T14:30:45");
                    assertThat(record.getMsisdn()).isEqualTo("1234567890");
                    assertThat(record.getImsi()).isEqualTo("310410123456789");
                });
    }

    @Test
    void shouldMapNullMsisdnAndImsiToEmptyStrings() {
        SearchRequest request = new SearchRequest();
        request.setRecordDateStart(LocalDateTime.of(2026, 1, 1, 0, 0, 0));
        request.setRecordDateEnd(LocalDateTime.of(2026, 1, 31, 23, 59, 59));

        CallDetailRecordProjection projection = mock(CallDetailRecordProjection.class);
        when(projection.getRecordDate()).thenReturn(LocalDateTime.of(2026, 1, 15, 14, 30, 45));
        when(projection.getMsisdn()).thenReturn(null);
        when(projection.getImsi()).thenReturn(null);

        doReturn(List.of(projection)).when(repository).findBy(
                (Specification<CallDetailRecord>) any(Specification.class),
                any(Function.class)
        );

        List<CallDetailRecordResponse> response = service.searchRecords(request);

        assertThat(response)
                .hasSize(1)
                .first()
                .satisfies(record -> {
                    assertThat(record.getMsisdn()).isEmpty();
                    assertThat(record.getImsi()).isEmpty();
                });
    }
}






