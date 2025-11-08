package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.CriminalRepository;
import com.crimevault.crimevault.repository.CourtHearingRepository;
import com.crimevault.crimevault.repository.EvidenceRepository;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import com.crimevault.crimevault.repository.VictimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private CriminalRepository criminalRepository;

    @Autowired
    private VictimRepository victimRepository;

    @Autowired
    private PoliceOfficerRepository policeOfficerRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private CourtHearingRepository courtHearingRepository;

    @Autowired
    private EvidenceRepository evidenceRepository;

    @GetMapping("/home")
    public String dashboard(Model model) {
        // Statistics
        model.addAttribute("totalCriminals", criminalRepository.count());
        model.addAttribute("totalVictims", victimRepository.count());
        model.addAttribute("totalOfficers", policeOfficerRepository.count());
        model.addAttribute("totalCases", crimeCaseRepository.count());
        model.addAttribute("totalHearings", courtHearingRepository.count());
        model.addAttribute("totalEvidence", evidenceRepository.count());
        
        // Pending and resolved cases
        long pendingCases = crimeCaseRepository.findByStatus("Open").size() + 
                           crimeCaseRepository.findByStatus("Under Investigation").size();
        long resolvedCases = crimeCaseRepository.findByStatus("Resolved").size();
        
        model.addAttribute("pendingCases", pendingCases);
        model.addAttribute("resolvedCases", resolvedCases);
        
        return "home";
    }
}

