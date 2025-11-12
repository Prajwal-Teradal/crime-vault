package com.crimevault.crimevault.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "crime_cases")
public class CrimeCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String crimeType;
    private String description;
    private LocalDate crimeDate;
    private LocalDate dateReported;
    private String location;
    private String status; // e.g., "Open", "Under Investigation", "Evidence Collected", "Resolved"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "officer_id", 
                referencedColumnName = "id", 
                foreignKey = @ForeignKey(name = "FK_crime_cases_officer_id"),
                nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private PoliceOfficer assignedPoliceOfficer;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "criminal_case",
            joinColumns = @JoinColumn(name = "case_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "criminal_id", referencedColumnName = "id")
    )
    private Set<Criminal> associatedCriminals = new HashSet<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "victim_case",
            joinColumns = @JoinColumn(name = "case_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "victim_id", referencedColumnName = "id")
    )
    private Set<Victim> victims = new HashSet<>();

    @OneToMany(mappedBy = "crimeCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CourtHearing> courtHearings = new HashSet<>();

    @OneToMany(mappedBy = "associatedCrimeCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Evidence> evidence = new HashSet<>();

    // Constructors
    public CrimeCase() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCrimeType() {
        return crimeType;
    }

    public void setCrimeType(String crimeType) {
        this.crimeType = crimeType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getCrimeDate() {
        return crimeDate;
    }

    public void setCrimeDate(LocalDate crimeDate) {
        this.crimeDate = crimeDate;
    }

    public LocalDate getDateReported() {
        return dateReported;
    }

    public void setDateReported(LocalDate dateReported) {
        this.dateReported = dateReported;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public PoliceOfficer getAssignedPoliceOfficer() {
        return assignedPoliceOfficer;
    }

    public void setAssignedPoliceOfficer(PoliceOfficer assignedPoliceOfficer) {
        this.assignedPoliceOfficer = assignedPoliceOfficer;
    }

    public Set<Criminal> getAssociatedCriminals() {
        return associatedCriminals;
    }

    public void setAssociatedCriminals(Set<Criminal> associatedCriminals) {
        this.associatedCriminals = associatedCriminals;
    }

    public Set<Victim> getVictims() {
        return victims;
    }

    public void setVictims(Set<Victim> victims) {
        this.victims = victims;
    }

    public Set<CourtHearing> getCourtHearings() {
        return courtHearings;
    }

    public void setCourtHearings(Set<CourtHearing> courtHearings) {
        this.courtHearings = courtHearings;
    }

    public Set<Evidence> getEvidence() {
        return evidence;
    }

    public void setEvidence(Set<Evidence> evidence) {
        this.evidence = evidence;
    }
}

