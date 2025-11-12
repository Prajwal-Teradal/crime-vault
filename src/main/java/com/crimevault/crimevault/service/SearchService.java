package com.crimevault.crimevault.service;

import com.crimevault.crimevault.model.CourtHearing;
import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.Criminal;
import com.crimevault.crimevault.model.Evidence;
import com.crimevault.crimevault.model.PoliceOfficer;
import com.crimevault.crimevault.model.Victim;
import com.crimevault.crimevault.repository.CourtHearingRepository;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.CriminalRepository;
import com.crimevault.crimevault.repository.EvidenceRepository;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import com.crimevault.crimevault.repository.VictimRepository;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
public class SearchService {

    private final CriminalRepository criminalRepository;
    private final CrimeCaseRepository crimeCaseRepository;
    private final VictimRepository victimRepository;
    private final PoliceOfficerRepository policeOfficerRepository;
    private final CourtHearingRepository courtHearingRepository;
    private final EvidenceRepository evidenceRepository;

    public SearchService(CriminalRepository criminalRepository,
                         CrimeCaseRepository crimeCaseRepository,
                         VictimRepository victimRepository,
                         PoliceOfficerRepository policeOfficerRepository,
                         CourtHearingRepository courtHearingRepository,
                         EvidenceRepository evidenceRepository) {
        this.criminalRepository = criminalRepository;
        this.crimeCaseRepository = crimeCaseRepository;
        this.victimRepository = victimRepository;
        this.policeOfficerRepository = policeOfficerRepository;
        this.courtHearingRepository = courtHearingRepository;
        this.evidenceRepository = evidenceRepository;
    }

    public List<Criminal> searchCriminals(String name, String crimeType, Long caseId) {
        Specification<Criminal> spec = null;

        if (StringUtils.hasText(name)) {
            Specification<Criminal> nameSpec = (root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%");
            spec = combine(spec, nameSpec);
        }

        if (StringUtils.hasText(crimeType)) {
            String lowered = crimeType.trim().toLowerCase();
            Specification<Criminal> crimeTypeSpec = (root, query, cb) -> {
                var join = root.join("crimeCases", JoinType.LEFT);
                query.distinct(true);
                return cb.like(cb.lower(join.get("crimeType")), "%" + lowered + "%");
            };
            spec = combine(spec, crimeTypeSpec);
        }

        if (caseId != null) {
            Specification<Criminal> caseSpec = (root, query, cb) -> {
                var join = root.join("crimeCases", JoinType.LEFT);
                query.distinct(true);
                return cb.equal(join.get("id"), caseId);
            };
            spec = combine(spec, caseSpec);
        }

        return spec == null ? criminalRepository.findAll() : criminalRepository.findAll(spec);
    }

    public List<CrimeCase> searchCrimeCases(String keyword,
                                            String status,
                                            String crimeType,
                                            LocalDate reportedStart,
                                            LocalDate reportedEnd) {
        Specification<CrimeCase> spec = null;

        if (StringUtils.hasText(keyword)) {
            String lowered = keyword.trim().toLowerCase();
            Specification<CrimeCase> keywordSpec = (root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("title")), "%" + lowered + "%"),
                            cb.like(cb.lower(root.get("description")), "%" + lowered + "%")
                    );
            spec = combine(spec, keywordSpec);
        }

        if (StringUtils.hasText(status)) {
            Specification<CrimeCase> statusSpec = (root, query, cb) ->
                    cb.equal(root.get("status"), status);
            spec = combine(spec, statusSpec);
        }

        if (StringUtils.hasText(crimeType)) {
            String lowered = crimeType.trim().toLowerCase();
            Specification<CrimeCase> crimeTypeSpec = (root, query, cb) ->
                    cb.like(cb.lower(root.get("crimeType")), "%" + lowered + "%");
            spec = combine(spec, crimeTypeSpec);
        }

        if (reportedStart != null) {
            Specification<CrimeCase> startSpec = (root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("dateReported"), reportedStart);
            spec = combine(spec, startSpec);
        }

        if (reportedEnd != null) {
            Specification<CrimeCase> endSpec = (root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("dateReported"), reportedEnd);
            spec = combine(spec, endSpec);
        }

        return spec == null ? crimeCaseRepository.findAll() : crimeCaseRepository.findAll(spec);
    }

    public List<Victim> searchVictims(String name, Long caseId) {
        Specification<Victim> spec = null;

        if (StringUtils.hasText(name)) {
            Specification<Victim> nameSpec = (root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%");
            spec = combine(spec, nameSpec);
        }

        if (caseId != null) {
            Specification<Victim> caseSpec = (root, query, cb) -> {
                var join = root.join("crimeCases", JoinType.LEFT);
                query.distinct(true);
                return cb.equal(join.get("id"), caseId);
            };
            spec = combine(spec, caseSpec);
        }

        return spec == null ? victimRepository.findAll() : victimRepository.findAll(spec);
    }

    public List<PoliceOfficer> searchOfficers(String name, String rank) {
        Specification<PoliceOfficer> spec = null;

        if (StringUtils.hasText(name)) {
            Specification<PoliceOfficer> nameSpec = (root, query, cb) ->
                    cb.like(cb.lower(root.get("name")), "%" + name.trim().toLowerCase() + "%");
            spec = combine(spec, nameSpec);
        }

        if (StringUtils.hasText(rank)) {
            Specification<PoliceOfficer> rankSpec = (root, query, cb) ->
                    cb.like(cb.lower(root.get("rank")), "%" + rank.trim().toLowerCase() + "%");
            spec = combine(spec, rankSpec);
        }

        return spec == null ? policeOfficerRepository.findAll() : policeOfficerRepository.findAll(spec);
    }

    public List<CourtHearing> searchHearings(Long caseId, String status, LocalDate date) {
        Specification<CourtHearing> spec = null;

        if (caseId != null) {
            Specification<CourtHearing> caseSpec = (root, query, cb) ->
                    cb.equal(root.get("crimeCase").get("id"), caseId);
            spec = combine(spec, caseSpec);
        }

        if (StringUtils.hasText(status)) {
            Specification<CourtHearing> statusSpec = (root, query, cb) ->
                    cb.equal(root.get("status"), status);
            spec = combine(spec, statusSpec);
        }

        if (date != null) {
            Specification<CourtHearing> dateSpec = (root, query, cb) ->
                    cb.equal(root.get("hearingDate"), date);
            spec = combine(spec, dateSpec);
        }

        return spec == null ? courtHearingRepository.findAll() : courtHearingRepository.findAll(spec);
    }

    public List<Evidence> searchEvidence(String keyword, String type, Long caseId) {
        Specification<Evidence> spec = null;

        if (StringUtils.hasText(keyword)) {
            String lowered = keyword.trim().toLowerCase();
            Specification<Evidence> keywordSpec = (root, query, cb) ->
                    cb.or(
                            cb.like(cb.lower(root.get("name")), "%" + lowered + "%"),
                            cb.like(cb.lower(root.get("description")), "%" + lowered + "%")
                    );
            spec = combine(spec, keywordSpec);
        }

        if (StringUtils.hasText(type)) {
            Specification<Evidence> typeSpec = (root, query, cb) ->
                    cb.equal(root.get("type"), type);
            spec = combine(spec, typeSpec);
        }

        if (caseId != null) {
            Specification<Evidence> caseSpec = (root, query, cb) ->
                    cb.equal(root.get("associatedCrimeCase").get("id"), caseId);
            spec = combine(spec, caseSpec);
        }

        return spec == null ? evidenceRepository.findAll() : evidenceRepository.findAll(spec);
    }

    private <T> Specification<T> combine(Specification<T> base, Specification<T> addition) {
        if (base == null) {
            return addition;
        }
        if (addition == null) {
            return base;
        }
        return base.and(addition);
    }
}

