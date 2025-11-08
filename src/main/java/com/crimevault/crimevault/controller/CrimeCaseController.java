package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.PoliceOfficer;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.CriminalRepository;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import com.crimevault.crimevault.repository.VictimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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

    @GetMapping("/list")
    public String listCases(Model model) {
        model.addAttribute("cases", crimeCaseRepository.findAll());
        return "case/list-case";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("crimeCase", new CrimeCase());
        model.addAttribute("officers", policeOfficerRepository.findAll());
        model.addAttribute("criminals", criminalRepository.findAll());
        model.addAttribute("victims", victimRepository.findAll());
        return "case/add-case";
    }

    @PostMapping("/add")
    public String saveCase(@ModelAttribute CrimeCase crimeCase,
                          @RequestParam(required = false) Long officerId,
                          @RequestParam(required = false) List<Long> criminalIds,
                          @RequestParam(required = false) List<Long> victimIds) {
        if (officerId != null) {
            PoliceOfficer officer = policeOfficerRepository.findById(officerId).orElse(null);
            crimeCase.setAssignedPoliceOfficer(officer);
        }
        if (criminalIds != null && !criminalIds.isEmpty()) {
            crimeCase.setAssociatedCriminals(
                    criminalIds.stream()
                            .map(id -> criminalRepository.findById(id).orElse(null))
                            .filter(c -> c != null)
                            .collect(Collectors.toSet())
            );
        }
        if (victimIds != null && !victimIds.isEmpty()) {
            crimeCase.setVictims(
                    victimIds.stream()
                            .map(id -> victimRepository.findById(id).orElse(null))
                            .filter(v -> v != null)
                            .collect(Collectors.toSet())
            );
        }
        crimeCaseRepository.save(crimeCase);
        return "redirect:/case/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        CrimeCase crimeCase = crimeCaseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + id));
        model.addAttribute("crimeCase", crimeCase);
        model.addAttribute("officers", policeOfficerRepository.findAll());
        model.addAttribute("criminals", criminalRepository.findAll());
        model.addAttribute("victims", victimRepository.findAll());
        return "case/add-case";
    }

    @PostMapping("/update/{id}")
    public String updateCase(@PathVariable Long id,
                            @ModelAttribute CrimeCase crimeCase,
                            @RequestParam(required = false) Long officerId,
                            @RequestParam(required = false) List<Long> criminalIds,
                            @RequestParam(required = false) List<Long> victimIds) {
        crimeCase.setId(id);
        if (officerId != null) {
            PoliceOfficer officer = policeOfficerRepository.findById(officerId).orElse(null);
            crimeCase.setAssignedPoliceOfficer(officer);
        }
        if (criminalIds != null && !criminalIds.isEmpty()) {
            crimeCase.setAssociatedCriminals(
                    criminalIds.stream()
                            .map(cid -> criminalRepository.findById(cid).orElse(null))
                            .filter(c -> c != null)
                            .collect(Collectors.toSet())
            );
        }
        if (victimIds != null && !victimIds.isEmpty()) {
            crimeCase.setVictims(
                    victimIds.stream()
                            .map(vid -> victimRepository.findById(vid).orElse(null))
                            .filter(v -> v != null)
                            .collect(Collectors.toSet())
            );
        }
        crimeCaseRepository.save(crimeCase);
        return "redirect:/case/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteCase(@PathVariable Long id) {
        crimeCaseRepository.deleteById(id);
        return "redirect:/case/list";
    }
}

