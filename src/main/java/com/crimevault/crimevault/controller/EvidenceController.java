package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.Evidence;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.EvidenceRepository;
import com.crimevault.crimevault.service.FileStorageService;
import com.crimevault.crimevault.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/evidence")
public class EvidenceController {

    @Autowired
    private EvidenceRepository evidenceRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private SearchService searchService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/list")
    public String listEvidence(@RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "type", required = false) String type,
                               @RequestParam(value = "caseId", required = false) Long caseId,
                               Model model) {
        List<Evidence> evidenceList = searchService.searchEvidence(keyword, type, caseId);
        model.addAttribute("evidenceList", evidenceList);
        model.addAttribute("cases", crimeCaseRepository.findAll());
        model.addAttribute("keywordFilter", keyword);
        model.addAttribute("typeFilter", type);
        model.addAttribute("caseFilter", caseId);
        return "evidence/list-evidence";
    }

    @GetMapping("/add")
    public String showAddForm(@RequestParam(value = "caseId", required = false) Long caseId,
                              Model model) {
        model.addAttribute("evidence", new Evidence());
        model.addAttribute("cases", crimeCaseRepository.findAll());
        model.addAttribute("selectedCaseId", caseId);
        return "evidence/add-evidence";
    }

    @PostMapping("/add")
    public String saveEvidence(@ModelAttribute Evidence evidence,
                               @RequestParam(value = "caseId", required = false) Long caseId,
                               @RequestParam(value = "evidenceFile", required = false) MultipartFile evidenceFile,
                               Model model) {
        // Validate required case
        if (caseId == null || caseId <= 0) {
            model.addAttribute("uploadError", "Please select a crime case. This field is required.");
            model.addAttribute("evidence", evidence);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            return "evidence/add-evidence";
        }

        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        evidence.setAssociatedCrimeCase(crimeCase);

        try {
            if (evidenceFile != null && !evidenceFile.isEmpty()) {
                String stored = fileStorageService.storeFile(evidenceFile, "evidence");
                evidence.setFilePath(stored);
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to upload evidence file.");
            model.addAttribute("cases", crimeCaseRepository.findAll());
            model.addAttribute("selectedCaseId", caseId);
            return "evidence/add-evidence";
        }

        if (crimeCase.getStatus() == null || !crimeCase.getStatus().equals("Evidence Collected")) {
            crimeCase.setStatus("Evidence Collected");
            crimeCaseRepository.save(crimeCase);
        }

        evidenceRepository.save(evidence);
        return "redirect:/evidence/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Evidence evidence = evidenceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid evidence ID: " + id));
        model.addAttribute("evidence", evidence);
        model.addAttribute("cases", crimeCaseRepository.findAll());
        return "evidence/add-evidence";
    }

    @PostMapping("/update/{id}")
    public String updateEvidence(@PathVariable Long id,
                                 @ModelAttribute Evidence formEvidence,
                                 @RequestParam Long caseId,
                                 @RequestParam(value = "evidenceFile", required = false) MultipartFile evidenceFile,
                                 Model model) {
        Evidence existing = evidenceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid evidence ID: " + id));

        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));

        existing.setName(formEvidence.getName());
        existing.setType(formEvidence.getType());
        existing.setDescription(formEvidence.getDescription());
        existing.setCollectedDate(formEvidence.getCollectedDate());
        existing.setAssociatedCrimeCase(crimeCase);

        try {
            if (evidenceFile != null && !evidenceFile.isEmpty()) {
                fileStorageService.deleteFile(existing.getFilePath());
                String stored = fileStorageService.storeFile(evidenceFile, "evidence");
                existing.setFilePath(stored);
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to upload evidence file.");
            model.addAttribute("evidence", existing);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            model.addAttribute("selectedCaseId", caseId);
            return "evidence/add-evidence";
        }

        evidenceRepository.save(existing);
        return "redirect:/evidence/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteEvidence(@PathVariable Long id) {
        evidenceRepository.findById(id).ifPresent(evidence -> {
            fileStorageService.deleteFile(evidence.getFilePath());
            evidenceRepository.delete(evidence);
        });
        return "redirect:/evidence/list";
    }
}

