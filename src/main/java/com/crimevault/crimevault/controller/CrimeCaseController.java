package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.PoliceOfficer;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.CriminalRepository;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import com.crimevault.crimevault.repository.VictimRepository;
import com.crimevault.crimevault.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/case")
public class CrimeCaseController {

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private PoliceOfficerRepository policeOfficerRepository;

    @Autowired
    private CriminalRepository criminalRepository;

    @Autowired
    private VictimRepository victimRepository;

    @Autowired
    private SearchService searchService;

    @GetMapping("/list")
    public String listCases(@RequestParam(value = "keyword", required = false) String keyword,
                            @RequestParam(value = "status", required = false) String status,
                            @RequestParam(value = "crimeType", required = false) String crimeType,
                            @RequestParam(value = "reportedStart", required = false) String reportedStart,
                            @RequestParam(value = "reportedEnd", required = false) String reportedEnd,
                            Model model) {
        LocalDate start = parseDate(reportedStart);
        LocalDate end = parseDate(reportedEnd);

        List<CrimeCase> cases = searchService.searchCrimeCases(keyword, status, crimeType, start, end);

        model.addAttribute("cases", cases);
        model.addAttribute("keywordFilter", keyword);
        model.addAttribute("statusFilter", status);
        model.addAttribute("crimeTypeFilter", crimeType);
        model.addAttribute("reportedStartFilter", reportedStart);
        model.addAttribute("reportedEndFilter", reportedEnd);
        return "case/list-case";
    }

    @GetMapping("/view/{id}")
    public String viewCase(@PathVariable Long id, Model model) {
        CrimeCase crimeCase = crimeCaseRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + id));
        model.addAttribute("crimeCase", crimeCase);
        return "case/view-case";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("crimeCase", new CrimeCase());
        populateRelatedLists(model);
        return "case/add-case";
    }

    @PostMapping("/add")
    public String saveCase(@ModelAttribute CrimeCase crimeCase,
                           @RequestParam(value = "officerId", required = false) Long officerId,
                           @RequestParam(value = "criminalIds", required = false) List<Long> criminalIds,
                           @RequestParam(value = "victimIds", required = false) List<Long> victimIds,
                           Model model) {
        // Validate required officer
        if (officerId == null || officerId <= 0) {
            model.addAttribute("error", "Please select a police officer. This field is required.");
            model.addAttribute("crimeCase", crimeCase);
            populateRelatedLists(model);
            return "case/add-case";
        }

        // Validate officer exists
        PoliceOfficer officer = policeOfficerRepository.findById(officerId).orElse(null);
        if (officer == null) {
            model.addAttribute("error", "Selected police officer does not exist. Please select a valid officer.");
            model.addAttribute("crimeCase", crimeCase);
            populateRelatedLists(model);
            return "case/add-case";
        }

        try {
            // Apply relationships (this will set the officer)
            applyRelationships(crimeCase, officerId, criminalIds, victimIds);
            
            // Verify officer is set after applyRelationships
            if (crimeCase.getAssignedPoliceOfficer() == null || crimeCase.getAssignedPoliceOfficer().getId() == null) {
                model.addAttribute("error", "Police officer must be selected. Please try again.");
                model.addAttribute("crimeCase", crimeCase);
                populateRelatedLists(model);
                return "case/add-case";
            }
            
            crimeCaseRepository.save(crimeCase);
            return "redirect:/case/list";
        } catch (Exception e) {
            // Handle database constraint violations or other errors
            String errorMessage = "Failed to save case. ";
            String detailedError = e.getMessage() != null ? e.getMessage() : "Unknown error occurred.";
            
            // Log the full error for debugging
            System.err.println("Error saving case: " + detailedError);
            if (e.getCause() != null) {
                System.err.println("Caused by: " + e.getCause().getMessage());
            }
            e.printStackTrace();
            
            if (detailedError.contains("foreign key") || detailedError.contains("constraint")) {
                errorMessage += "Database constraint error detected. ";
                errorMessage += "The selected police officer (ID: " + officerId + ") may not exist in the database, ";
                errorMessage += "or there is a mismatch in the database schema. ";
                errorMessage += "Please verify the officer exists or run the database fix script.";
            } else {
                errorMessage += detailedError;
            }
            
            model.addAttribute("error", errorMessage);
            model.addAttribute("crimeCase", crimeCase);
            populateRelatedLists(model);
            return "case/add-case";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        CrimeCase crimeCase = crimeCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + id));
        model.addAttribute("crimeCase", crimeCase);
        populateRelatedLists(model);
        return "case/add-case";
    }

    @PostMapping("/update/{id}")
    public String updateCase(@PathVariable Long id,
                             @ModelAttribute CrimeCase formCase,
                             @RequestParam(value = "officerId", required = false) Long officerId,
                             @RequestParam(value = "criminalIds", required = false) List<Long> criminalIds,
                             @RequestParam(value = "victimIds", required = false) List<Long> victimIds,
                             Model model) {
        CrimeCase existingCase = crimeCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + id));

        // Validate required officer
        if (officerId == null || officerId <= 0) {
            model.addAttribute("error", "Please select a police officer. This field is required.");
            model.addAttribute("crimeCase", existingCase);
            populateRelatedLists(model);
            return "case/add-case";
        }

        // Validate officer exists
        PoliceOfficer officer = policeOfficerRepository.findById(officerId).orElse(null);
        if (officer == null) {
            model.addAttribute("error", "Selected police officer does not exist. Please select a valid officer.");
            model.addAttribute("crimeCase", existingCase);
            populateRelatedLists(model);
            return "case/add-case";
        }

        existingCase.setTitle(formCase.getTitle());
        existingCase.setCrimeType(formCase.getCrimeType());
        existingCase.setDescription(formCase.getDescription());
        existingCase.setCrimeDate(formCase.getCrimeDate());
        existingCase.setDateReported(formCase.getDateReported());
        existingCase.setLocation(formCase.getLocation());
        existingCase.setStatus(formCase.getStatus());

        try {
            applyRelationships(existingCase, officerId, criminalIds, victimIds);
            
            // Verify officer is set before save
            if (existingCase.getAssignedPoliceOfficer() == null || existingCase.getAssignedPoliceOfficer().getId() == null) {
                model.addAttribute("error", "Police officer must be selected. Please try again.");
                model.addAttribute("crimeCase", existingCase);
                populateRelatedLists(model);
                return "case/add-case";
            }
            
            crimeCaseRepository.save(existingCase);
            return "redirect:/case/list";
        } catch (Exception e) {
            // Handle database constraint violations or other errors
            String errorMessage = "Failed to update case. ";
            String detailedError = e.getMessage() != null ? e.getMessage() : "Unknown error occurred.";
            
            // Log the full error for debugging
            System.err.println("Error updating case: " + detailedError);
            if (e.getCause() != null) {
                System.err.println("Caused by: " + e.getCause().getMessage());
            }
            e.printStackTrace();
            
            if (detailedError.contains("foreign key") || detailedError.contains("constraint")) {
                errorMessage += "Database constraint error detected. ";
                errorMessage += "The selected police officer (ID: " + officerId + ") may not exist in the database, ";
                errorMessage += "or there is a mismatch in the database schema. ";
                errorMessage += "Please verify the officer exists or run the database fix script.";
            } else {
                errorMessage += detailedError;
            }
            
            model.addAttribute("error", errorMessage);
            model.addAttribute("crimeCase", existingCase);
            populateRelatedLists(model);
            return "case/add-case";
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteCase(@PathVariable Long id) {
        crimeCaseRepository.deleteById(id);
        return "redirect:/case/list";
    }

    private void applyRelationships(CrimeCase crimeCase,
                                     Long officerId,
                                     List<Long> criminalIds,
                                     List<Long> victimIds) {
        // Officer is required - validation should happen before this method is called
        if (officerId != null && officerId > 0) {
            PoliceOfficer officer = policeOfficerRepository.findById(officerId)
                    .orElseThrow(() -> new IllegalArgumentException("Police officer with ID " + officerId + " not found"));
            crimeCase.setAssignedPoliceOfficer(officer);
        }

        Set<Long> criminalIdSet = criminalIds != null ? new HashSet<>(criminalIds) : new HashSet<>();
        crimeCase.setAssociatedCriminals(
                criminalIdSet.stream()
                        .map(id -> criminalRepository.findById(id).orElse(null))
                        .filter(c -> c != null)
                        .collect(Collectors.toSet()));

        Set<Long> victimIdSet = victimIds != null ? new HashSet<>(victimIds) : new HashSet<>();
        crimeCase.setVictims(
                victimIdSet.stream()
                        .map(id -> victimRepository.findById(id).orElse(null))
                        .filter(v -> v != null)
                        .collect(Collectors.toSet()));
    }

    private void populateRelatedLists(Model model) {
        model.addAttribute("officers", policeOfficerRepository.findAll());
        model.addAttribute("criminals", criminalRepository.findAll());
        model.addAttribute("victims", victimRepository.findAll());
    }

    private LocalDate parseDate(String value) {
         if (value == null || value.isBlank()) {
             return null;
         }
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }
}

