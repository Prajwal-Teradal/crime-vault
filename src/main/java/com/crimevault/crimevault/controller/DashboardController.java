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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
        long totalCases = crimeCaseRepository.count();
        model.addAttribute("totalCriminals", criminalRepository.count());
        model.addAttribute("totalVictims", victimRepository.count());
        model.addAttribute("totalOfficers", policeOfficerRepository.count());
        model.addAttribute("totalCases", totalCases);
        model.addAttribute("totalHearings", courtHearingRepository.count());
        model.addAttribute("totalEvidence", evidenceRepository.count());
        
        // Pending and resolved cases
        long pendingCases;
        long resolvedCases;

        List<String> pendingHearingStatuses = List.of("scheduled", "postponed")
                .stream()
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toList());
        Set<Long> resolvedCaseIds = new HashSet<>(courtHearingRepository.findDistinctCaseIdsByStatusIgnoreCase("completed"));
        Set<Long> pendingCaseIds = courtHearingRepository.findDistinctCaseIdsByStatusInIgnoreCase(pendingHearingStatuses)
                .stream()
                .filter(id -> !resolvedCaseIds.contains(id))
                .collect(Collectors.toSet());

        if (!resolvedCaseIds.isEmpty() || !pendingCaseIds.isEmpty()) {
            resolvedCases = resolvedCaseIds.size();
            pendingCases = pendingCaseIds.size();
        } else {
            List<String> pendingStatuses = List.of("open", "under investigation", "evidence collected")
                    .stream()
                    .map(String::trim)
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());
            resolvedCases = crimeCaseRepository.countByStatusIgnoreCase("resolved");
            pendingCases = Math.max(0, crimeCaseRepository.countByStatusInIgnoreCase(pendingStatuses));
            if (pendingCases == 0 && totalCases > resolvedCases) {
                pendingCases = totalCases - resolvedCases;
            }
        }
        
        model.addAttribute("pendingCases", pendingCases);
        model.addAttribute("resolvedCases", resolvedCases);
        
        return "home";
    }
}

