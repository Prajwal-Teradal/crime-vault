package com.crimevault.crimevault.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "court_hearings")
public class CourtHearing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "case_id")
    private CrimeCase crimeCase;

    private String courtName;
    private String judgeName;
    private LocalDate hearingDate;
    private String verdict;
    private String remarks;
    private String status; // e.g., "Scheduled", "Completed", "Postponed"

    // Constructors
    public CourtHearing() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CrimeCase getCrimeCase() {
        return crimeCase;
    }

    public void setCrimeCase(CrimeCase crimeCase) {
        this.crimeCase = crimeCase;
    }

    public String getCourtName() {
        return courtName;
    }

    public void setCourtName(String courtName) {
        this.courtName = courtName;
    }

    public String getJudgeName() {
        return judgeName;
    }

    public void setJudgeName(String judgeName) {
        this.judgeName = judgeName;
    }

    public LocalDate getHearingDate() {
        return hearingDate;
    }

    public void setHearingDate(LocalDate hearingDate) {
        this.hearingDate = hearingDate;
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

