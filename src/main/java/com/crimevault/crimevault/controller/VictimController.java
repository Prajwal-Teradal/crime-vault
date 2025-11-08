package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.Victim;
import com.crimevault.crimevault.repository.VictimRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/victim")
public class VictimController {

    @Autowired
    private VictimRepository victimRepository;

    @GetMapping("/list")
    public String listVictims(Model model) {
        model.addAttribute("victims", victimRepository.findAll());
        return "victim/list-victim";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("victim", new Victim());
        return "victim/add-victim";
    }

    @PostMapping("/add")
    public String saveVictim(@ModelAttribute Victim victim) {
        victimRepository.save(victim);
        return "redirect:/victim/list";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Victim victim = victimRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid victim ID: " + id));
        model.addAttribute("victim", victim);
        return "victim/add-victim";
    }

    @GetMapping("/delete/{id}")
    public String deleteVictim(@PathVariable Long id) {
        victimRepository.deleteById(id);
        return "redirect:/victim/list";
    }
}

