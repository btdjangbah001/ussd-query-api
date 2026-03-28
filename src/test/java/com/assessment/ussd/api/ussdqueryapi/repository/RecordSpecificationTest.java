package com.assessment.ussd.api.ussdqueryapi.repository;

import com.assessment.ussd.api.ussdqueryapi.domain.CallDetailRecord;
import com.assessment.ussd.api.ussdqueryapi.dto.SearchRequest;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecordSpecificationTest {

    @Test
    @SuppressWarnings("unchecked")
    void shouldBuildPredicateWithDateRangeOnlyWhenMsisdnAndImsiAreMissing() {
        SearchRequest request = new SearchRequest();
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 31, 23, 59, 59);
        request.setRecordDateStart(start);
        request.setRecordDateEnd(end);

        Root<CallDetailRecord> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<LocalDateTime> recordDatePath = mock(Path.class);
        Predicate betweenPredicate = mock(Predicate.class);

        when(root.get("recordDate")).thenReturn((Path) recordDatePath);
        when(cb.between(recordDatePath, start, end)).thenReturn(betweenPredicate);

        Specification<CallDetailRecord> specification = RecordSpecification.createSpecification(request);
        Predicate predicate = specification.toPredicate(root, query, cb);

        assertThat(predicate).isEqualTo(betweenPredicate);
        verify(root).get("recordDate");
        verify(cb).between(recordDatePath, start, end);
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldBuildPredicateWithDateRangeAndOptionalFilters() {
        SearchRequest request = new SearchRequest();
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 31, 23, 59, 59);
        request.setRecordDateStart(start);
        request.setRecordDateEnd(end);
        request.setMsisdn("1234567890");
        request.setImsi("310410123456789");

        Root<CallDetailRecord> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        Path<LocalDateTime> recordDatePath = mock(Path.class);
        Path<String> msisdnPath = mock(Path.class);
        Path<String> imsiPath = mock(Path.class);
        Predicate betweenPredicate = mock(Predicate.class);
        Predicate msisdnPredicate = mock(Predicate.class);
        Predicate imsiPredicate = mock(Predicate.class);
        Predicate dateAndMsisdnPredicate = mock(Predicate.class);
        Predicate combinedPredicate = mock(Predicate.class);

        when(root.get("recordDate")).thenReturn((Path) recordDatePath);
        when(root.get("msisdn")).thenReturn((Path) msisdnPath);
        when(root.get("imsi")).thenReturn((Path) imsiPath);
        when(cb.between(recordDatePath, start, end)).thenReturn(betweenPredicate);
        when(cb.equal(msisdnPath, "1234567890")).thenReturn(msisdnPredicate);
        when(cb.equal(imsiPath, "310410123456789")).thenReturn(imsiPredicate);
        when(cb.and(betweenPredicate, msisdnPredicate)).thenReturn(dateAndMsisdnPredicate);
        when(cb.and(dateAndMsisdnPredicate, imsiPredicate)).thenReturn(combinedPredicate);

        Specification<CallDetailRecord> specification = RecordSpecification.createSpecification(request);
        Predicate predicate = specification.toPredicate(root, query, cb);

        assertThat(predicate).isEqualTo(combinedPredicate);
        verify(root).get("recordDate");
        verify(root).get("msisdn");
        verify(root).get("imsi");
        verify(cb).between(recordDatePath, start, end);
        verify(cb).equal(msisdnPath, "1234567890");
        verify(cb).equal(imsiPath, "310410123456789");
        verify(cb).and(betweenPredicate, msisdnPredicate);
        verify(cb).and(dateAndMsisdnPredicate, imsiPredicate);
    }
}


