package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.PoliceOfficer;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/police")
public class PoliceOfficerController {

    @Autowired
    private PoliceOfficerRepository policeOfficerRepository;

    // ✅ 1. List all officers
    @GetMapping("/list")
    public String listPolice(Model model) {
        model.addAttribute("policeOfficers", policeOfficerRepository.findAll());
        return "police-list";
    }

    // ✅ 2. Show add form
    @GetMapping("/add")
    public String showAddPoliceForm(Model model) {
        model.addAttribute("policeOfficer", new PoliceOfficer());
        return "add-police";
    }

    // ✅ 3. Handle add form submission
    @PostMapping("/add")
    public String savePoliceOfficer(@ModelAttribute PoliceOfficer policeOfficer) {
        policeOfficerRepository.save(policeOfficer);
        return "redirect:/police/list";
    }

    // ✅ 4. Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        PoliceOfficer officer = policeOfficerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Officer ID: " + id));
        model.addAttribute("policeOfficer", officer);
        return "edit-police";
    }

    // ✅ 5. Handle update submission
    @PostMapping("/update/{id}")
    public String updateOfficer(@PathVariable("id") Long id, @ModelAttribute PoliceOfficer policeOfficer) {
        policeOfficer.setId(id);
        policeOfficerRepository.save(policeOfficer);
        return "redirect:/police/list";
    }

    // ✅ 6. Delete officer
    @GetMapping("/delete/{id}")
    public String deleteOfficer(@PathVariable("id") Long id) {
        policeOfficerRepository.deleteById(id);
        return "redirect:/police/list";
    }
}
