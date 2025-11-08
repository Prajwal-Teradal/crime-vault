package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CourtHearing;
import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.repository.CourtHearingRepository;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/court")
public class CourtController {

    @Autowired
    private CourtHearingRepository courtHearingRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @GetMapping("/list")
    public String listCourtHearings(Model model) {
        model.addAttribute("hearings", courtHearingRepository.findAll());
        return "court/list-court";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("hearing", new CourtHearing());
        model.addAttribute("cases", crimeCaseRepository.findAll());
        return "court/add-court";
    }

    @PostMapping("/add")
    public String saveHearing(@ModelAttribute CourtHearing hearing,
                             @RequestParam Long caseId) {
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        hearing.setCrimeCase(crimeCase);
        courtHearingRepository.save(hearing);
        return "redirect:/court/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        CourtHearing hearing = courtHearingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid hearing ID: " + id));
        model.addAttribute("hearing", hearing);
        model.addAttribute("cases", crimeCaseRepository.findAll());
        return "court/add-court";
    }

    @PostMapping("/update/{id}")
    public String updateHearing(@PathVariable Long id,
                               @ModelAttribute CourtHearing hearing,
                               @RequestParam Long caseId) {
        hearing.setId(id);
        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        hearing.setCrimeCase(crimeCase);
        courtHearingRepository.save(hearing);
        return "redirect:/court/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteHearing(@PathVariable Long id) {
        courtHearingRepository.deleteById(id);
        return "redirect:/court/list";
    }
}

