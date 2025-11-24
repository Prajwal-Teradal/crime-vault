package com.crimevault.crimevault.repository;

import com.crimevault.crimevault.model.CourtHearing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;

@Repository
public interface CourtHearingRepository extends JpaRepository<CourtHearing, Long>, JpaSpecificationExecutor<CourtHearing> {
    List<CourtHearing> findByCrimeCaseId(Long caseId);
    List<CourtHearing> findByStatus(String status);

    @Query("SELECT DISTINCT ch.crimeCase.id FROM CourtHearing ch WHERE LOWER(TRIM(ch.status)) = LOWER(TRIM(:status))")
    List<Long> findDistinctCaseIdsByStatusIgnoreCase(@Param("status") String status);

    @Query("SELECT DISTINCT ch.crimeCase.id FROM CourtHearing ch WHERE LOWER(TRIM(ch.status)) IN :statuses")
    List<Long> findDistinctCaseIdsByStatusInIgnoreCase(@Param("statuses") Collection<String> statuses);
}

