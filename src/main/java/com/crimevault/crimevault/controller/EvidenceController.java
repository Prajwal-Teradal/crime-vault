package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.Evidence;
import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.repository.EvidenceRepository;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/evidence")
public class EvidenceController {

    @Autowired
    private EvidenceRepository evidenceRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @GetMapping("/list")
    public String listEvidence(Model model) {
        model.addAttribute("evidenceList", evidenceRepository.findAll());
        return "evidence/list-evidence";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("evidence", new Evidence());
        model.addAttribute("cases", crimeCaseRepository.findAll());
        return "evidence/add-evidence";
    }

    @PostMapping("/add")
    public String saveEvidence(@ModelAttribute Evidence evidence,
                              @RequestParam Long caseId) {
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        evidence.setAssociatedCrimeCase(crimeCase);
        
        // Update case status to "Evidence Collected" when evidence is added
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
                                @ModelAttribute Evidence evidence,
                                @RequestParam Long caseId) {
        evidence.setId(id);
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        evidence.setAssociatedCrimeCase(crimeCase);
        evidenceRepository.save(evidence);
        return "redirect:/evidence/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteEvidence(@PathVariable Long id) {
        evidenceRepository.deleteById(id);
        return "redirect:/evidence/list";
    }
}

