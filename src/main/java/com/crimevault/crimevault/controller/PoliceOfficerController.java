package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.PoliceOfficer;
import com.crimevault.crimevault.repository.PoliceOfficerRepository;
import com.crimevault.crimevault.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/police")
public class PoliceOfficerController {

    @Autowired
    private PoliceOfficerRepository policeOfficerRepository;

    @Autowired
    private SearchService searchService;

    @GetMapping("/list")
    public String listPolice(@RequestParam(value = "name", required = false) String name,
                             @RequestParam(value = "rank", required = false) String rank,
                             Model model) {
        List<PoliceOfficer> officers = searchService.searchOfficers(name, rank);
        model.addAttribute("policeOfficers", officers);
        model.addAttribute("nameFilter", name);
        model.addAttribute("rankFilter", rank);
        return "police-list";
    }

    @GetMapping("/add")
    public String showAddPoliceForm(Model model) {
        model.addAttribute("policeOfficer", new PoliceOfficer());
        return "add-police";
    }

    @PostMapping("/add")
    public String savePoliceOfficer(@ModelAttribute PoliceOfficer policeOfficer) {
        policeOfficerRepository.save(policeOfficer);
        return "redirect:/police/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        PoliceOfficer officer = policeOfficerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Officer ID: " + id));
        model.addAttribute("policeOfficer", officer);
        return "edit-police";
    }

    @PostMapping("/update/{id}")
    public String updateOfficer(@PathVariable("id") Long id, @ModelAttribute PoliceOfficer formOfficer) {
        PoliceOfficer existing = policeOfficerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Officer ID: " + id));

        existing.setName(formOfficer.getName());
        existing.setRank(formOfficer.getRank());
        existing.setStation(formOfficer.getStation());
        existing.setContactNumber(formOfficer.getContactNumber());

        policeOfficerRepository.save(existing);
        return "redirect:/police/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteOfficer(@PathVariable("id") Long id) {
        policeOfficerRepository.deleteById(id);
        return "redirect:/police/list";
    }
}
