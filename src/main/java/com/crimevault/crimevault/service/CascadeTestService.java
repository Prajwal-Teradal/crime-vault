package com.crimevault.crimevault.service;

import com.crimevault.crimevault.model.*;
import com.crimevault.crimevault.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service class to demonstrate and test cascading behavior for foreign key relationships.
 * This service provides methods to test:
 * 1. Saving parent entities with child entities
 * 2. Updating parent attributes and verifying cascading updates
 * 3. Deleting parent entities and verifying cascading deletions
 */
@Service
@Transactional
public class CascadeTestService {

    @Autowired
    private PoliceOfficerRepository policeOfficerRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private EvidenceRepository evidenceRepository;

    @Autowired
    private CourtHearingRepository courtHearingRepository;

    @Autowired
    private CriminalRepository criminalRepository;

    @Autowired
    private VictimRepository victimRepository;

    /**
     * Test 1: Save a parent entity (PoliceOfficer) with child entities (CrimeCase)
     * This demonstrates cascade PERSIST and MERGE operations.
     */
    public PoliceOfficer savePoliceOfficerWithCases() {
        // Create a PoliceOfficer (parent)
        PoliceOfficer officer = new PoliceOfficer();
        officer.setName("John Doe");
        officer.setRank("Detective");
        officer.setStation("Downtown Station");
        officer.setContactNumber("555-0100");

        // Create CrimeCase (child) - will be cascaded when officer is saved
        CrimeCase case1 = new CrimeCase();
        case1.setTitle("Robbery Case #1");
        case1.setCrimeType("Robbery");
        case1.setDescription("Bank robbery investigation");
        case1.setDateReported(LocalDate.now());
        case1.setLocation("123 Main St");
        case1.setStatus("Open");
        case1.setAssignedPoliceOfficer(officer);

        CrimeCase case2 = new CrimeCase();
        case2.setTitle("Theft Case #1");
        case2.setCrimeType("Theft");
        case2.setDescription("Store theft investigation");
        case2.setDateReported(LocalDate.now());
        case2.setLocation("456 Oak Ave");
        case2.setStatus("Under Investigation");
        case2.setAssignedPoliceOfficer(officer);

        // Add cases to officer's collection
        Set<CrimeCase> cases = new HashSet<>();
        cases.add(case1);
        cases.add(case2);
        officer.setAssignedCases(cases);

        // Save parent - child entities will be cascaded
        return policeOfficerRepository.save(officer);
    }

    /**
     * Test 2: Save a CrimeCase with Evidence and CourtHearing (child entities)
     * This demonstrates cascade ALL operations for One-to-Many relationships.
     */
    public CrimeCase saveCaseWithEvidenceAndHearings(PoliceOfficer officer) {
        // Create a CrimeCase
        CrimeCase crimeCase = new CrimeCase();
        crimeCase.setTitle("Assault Case");
        crimeCase.setCrimeType("Assault");
        crimeCase.setDescription("Physical assault investigation");
        crimeCase.setDateReported(LocalDate.now());
        crimeCase.setLocation("789 Pine Rd");
        crimeCase.setStatus("Evidence Collected");
        crimeCase.setAssignedPoliceOfficer(officer);

        // Create Evidence (child) - will be cascaded when case is saved
        Evidence evidence1 = new Evidence();
        evidence1.setName("Weapon");
        evidence1.setType("Weapon");
        evidence1.setDescription("Knife found at crime scene");
        evidence1.setCollectedDate(LocalDate.now());
        evidence1.setAssociatedCrimeCase(crimeCase);

        Evidence evidence2 = new Evidence();
        evidence2.setName("Fingerprints");
        evidence2.setType("Document");
        evidence2.setDescription("Fingerprint samples");
        evidence2.setCollectedDate(LocalDate.now());
        evidence2.setAssociatedCrimeCase(crimeCase);

        // Create CourtHearing (child) - will be cascaded when case is saved
        CourtHearing hearing1 = new CourtHearing();
        hearing1.setCourtName("District Court");
        hearing1.setJudgeName("Judge Smith");
        hearing1.setHearingDate(LocalDate.now().plusDays(30));
        hearing1.setStatus("Scheduled");
        hearing1.setCrimeCase(crimeCase);

        // Add children to parent's collections
        Set<Evidence> evidenceSet = new HashSet<>();
        evidenceSet.add(evidence1);
        evidenceSet.add(evidence2);
        crimeCase.setEvidence(evidenceSet);

        Set<CourtHearing> hearingsSet = new HashSet<>();
        hearingsSet.add(hearing1);
        crimeCase.setCourtHearings(hearingsSet);

        // Save parent - all child entities will be cascaded
        return crimeCaseRepository.save(crimeCase);
    }

    /**
     * Test 3: Update a parent entity attribute and verify cascading behavior
     * This demonstrates that updating parent doesn't automatically update children,
     * but the relationship is maintained.
     */
    public CrimeCase updateCaseAndVerifyChildren(Long caseId, String newStatus) {
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("Case not found"));

        // Update parent attribute
        crimeCase.setStatus(newStatus);
        crimeCase.setLocation("Updated Location");

        // Update will cascade to children if they are part of the same entity graph
        // Save parent - children relationship is maintained
        return crimeCaseRepository.save(crimeCase);
    }

    /**
     * Test 4: Delete a parent entity (CrimeCase) and verify child entities (Evidence, CourtHearing) are deleted
     * This demonstrates cascade REMOVE and orphanRemoval behavior.
     */
    public void deleteCaseAndVerifyCascade(Long caseId) {
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("Case not found"));

        // Get child counts before deletion
        Long evidenceCountBefore = evidenceRepository.count();
        Long hearingCountBefore = courtHearingRepository.count();
        int caseEvidenceCount = crimeCase.getEvidence().size();
        int caseHearingCount = crimeCase.getCourtHearings().size();

        System.out.println("Before deletion - Case has " + caseEvidenceCount + " evidence items and " + caseHearingCount + " hearings");

        // Delete parent - children should be automatically deleted due to cascade ALL and orphanRemoval
        crimeCaseRepository.delete(crimeCase);

        // Verify children are deleted
        Long evidenceCountAfter = evidenceRepository.count();
        Long hearingCountAfter = courtHearingRepository.count();

        System.out.println("After deletion - Evidence count reduced by: " + (evidenceCountBefore - evidenceCountAfter));
        System.out.println("After deletion - Hearing count reduced by: " + (hearingCountBefore - hearingCountAfter));

        // Verify the case is deleted
        boolean caseExists = crimeCaseRepository.existsById(caseId);
        System.out.println("Case exists after deletion: " + caseExists);
    }

    /**
     * Test 5: Delete a PoliceOfficer and verify associated CrimeCases are deleted (if cascade is configured)
     * WARNING: This will delete all cases assigned to the officer!
     */
    public void deletePoliceOfficerAndVerifyCascade(Long officerId) {
        PoliceOfficer officer = policeOfficerRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        // Get case count before deletion
        int caseCountBefore = officer.getAssignedCases().size();
        Long totalCasesBefore = crimeCaseRepository.count();

        System.out.println("Before deletion - Officer has " + caseCountBefore + " assigned cases");

        // Delete parent - children should be automatically deleted due to cascade REMOVE
        policeOfficerRepository.delete(officer);

        // Verify cases are deleted
        Long totalCasesAfter = crimeCaseRepository.count();
        System.out.println("After deletion - Total cases reduced by: " + (totalCasesBefore - totalCasesAfter));

        // Verify the officer is deleted
        boolean officerExists = policeOfficerRepository.existsById(officerId);
        System.out.println("Officer exists after deletion: " + officerExists);
    }

    /**
     * Test 6: Add a child entity (Evidence) to an existing parent (CrimeCase)
     * This demonstrates that adding children validates parent exists.
     */
    public Evidence addEvidenceToCase(Long caseId) {
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new RuntimeException("Case not found"));

        // Create new evidence
        Evidence newEvidence = new Evidence();
        newEvidence.setName("New Evidence");
        newEvidence.setType("Document");
        newEvidence.setDescription("Additional evidence collected");
        newEvidence.setCollectedDate(LocalDate.now());
        newEvidence.setAssociatedCrimeCase(crimeCase);

        // Add to parent's collection - will be persisted when parent is saved
        crimeCase.getEvidence().add(newEvidence);
        crimeCaseRepository.save(crimeCase);

        return newEvidence;
    }

    /**
     * Test 7: Save a CrimeCase with Many-to-Many relationships (Criminals and Victims)
     * This demonstrates cascade PERSIST and MERGE for Many-to-Many relationships.
     */
    public CrimeCase saveCaseWithCriminalsAndVictims(PoliceOfficer officer) {
        // Create or get existing criminals
        Criminal criminal1 = new Criminal();
        criminal1.setName("Criminal One");
        criminal1.setDob("1990-01-01");
        criminal1.setGender("Male");
        criminal1.setAddress("123 Bad St");
        criminal1.setContactNumber("555-9999");
        criminal1.setStatus("Active");
        criminal1 = criminalRepository.save(criminal1);

        // Create or get existing victims
        Victim victim1 = new Victim();
        victim1.setName("Victim One");
        victim1.setDob("1985-05-15");
        victim1.setGender("Female");
        victim1.setAddress("456 Good St");
        victim1.setContact("555-1111");
        victim1 = victimRepository.save(victim1);

        // Create CrimeCase
        CrimeCase crimeCase = new CrimeCase();
        crimeCase.setTitle("Complex Case");
        crimeCase.setCrimeType("Fraud");
        crimeCase.setDescription("Complex fraud investigation");
        crimeCase.setDateReported(LocalDate.now());
        crimeCase.setLocation("789 Complex Ave");
        crimeCase.setStatus("Open");
        crimeCase.setAssignedPoliceOfficer(officer);

        // Add Many-to-Many relationships
        Set<Criminal> criminals = new HashSet<>();
        criminals.add(criminal1);
        crimeCase.setAssociatedCriminals(criminals);

        Set<Victim> victims = new HashSet<>();
        victims.add(victim1);
        crimeCase.setVictims(victims);

        // Save - Many-to-Many relationships will be maintained in join tables
        return crimeCaseRepository.save(crimeCase);
    }

    /**
     * Utility method to get all cases for an officer
     */
    public List<CrimeCase> getCasesForOfficer(Long officerId) {
        // Verify officer exists
        if (!policeOfficerRepository.existsById(officerId)) {
            throw new RuntimeException("Officer not found");
        }
        return crimeCaseRepository.findAll().stream()
                .filter(c -> c.getAssignedPoliceOfficer() != null && 
                            c.getAssignedPoliceOfficer().getId().equals(officerId))
                .toList();
    }

    /**
     * Utility method to get all evidence for a case
     */
    public List<Evidence> getEvidenceForCase(Long caseId) {
        // Verify case exists
        if (!crimeCaseRepository.existsById(caseId)) {
            throw new RuntimeException("Case not found");
        }
        return evidenceRepository.findAll().stream()
                .filter(e -> e.getAssociatedCrimeCase() != null && 
                            e.getAssociatedCrimeCase().getId().equals(caseId))
                .toList();
    }
}

