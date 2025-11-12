package com.crimevault.crimevault.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "police_officers")
public class PoliceOfficer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(name = "officer_rank")  // ✅ FIXED
    private String rank;

    private String station;
    private String contactNumber;

    @OneToMany(mappedBy = "assignedPoliceOfficer", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    private Set<CrimeCase> assignedCases = new HashSet<>();

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRank() { return rank; }
    public void setRank(String rank) { this.rank = rank; }

    public String getStation() { return station; }
    public void setStation(String station) { this.station = station; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public Set<CrimeCase> getAssignedCases() {
        return assignedCases;
    }

    public void setAssignedCases(Set<CrimeCase> assignedCases) {
        this.assignedCases = assignedCases;
    }
}
