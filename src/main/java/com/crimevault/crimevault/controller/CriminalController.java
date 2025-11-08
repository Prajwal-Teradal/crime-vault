package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.Criminal;
import com.crimevault.crimevault.repository.CriminalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CriminalController {

    @Autowired
    private CriminalRepository criminalRepository;


    // Show list of all criminals
    @GetMapping("/criminals")
    public String listCriminals(Model model) {
        model.addAttribute("criminals", criminalRepository.findAll());
        return "criminal-list";
    }

    // Add criminal form
    @GetMapping("/criminals/add")
    public String showAddForm(Model model) {
        model.addAttribute("criminal", new Criminal());
        return "criminal-form";
    }

    // Save new or edited criminal
    @PostMapping("/criminals/save")
    public String saveCriminal(@ModelAttribute("criminal") Criminal criminal) {
        criminalRepository.save(criminal);
        return "redirect:/criminals";
    }

    // ️ Edit an existing criminal
    @GetMapping("/criminals/edit/{id}")
    public String editCriminal(@PathVariable Long id, Model model) {
        Criminal criminal = criminalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid criminal ID: " + id));
        model.addAttribute("criminal", criminal);
        return "criminal-form";
    }

    //  Delete a criminal
    @GetMapping("/criminals/delete/{id}")
    public String deleteCriminal(@PathVariable Long id) {
        criminalRepository.deleteById(id);
        return "redirect:/criminals";
    }


}
