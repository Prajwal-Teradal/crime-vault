package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.Victim;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.VictimRepository;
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
@RequestMapping("/victim")
public class VictimController {

    @Autowired
    private VictimRepository victimRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private SearchService searchService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/list")
    public String listVictims(@RequestParam(value = "name", required = false) String name,
                              @RequestParam(value = "caseId", required = false) Long caseId,
                              Model model) {
        List<Victim> victims = searchService.searchVictims(name, caseId);
        List<CrimeCase> cases = crimeCaseRepository.findAll();

        model.addAttribute("victims", victims);
        model.addAttribute("cases", cases);
        model.addAttribute("nameFilter", name);
        model.addAttribute("caseFilter", caseId);
        return "victim/list-victim";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("victim", new Victim());
        return "victim/add-victim";
    }

    @PostMapping("/add")
    public String saveVictim(@ModelAttribute Victim victim,
                             @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                             Model model) {
        Victim existing = null;
        if (victim.getId() != null) {
            existing = victimRepository.findById(victim.getId()).orElse(null);
        }

        try {
            if (photoFile != null && !photoFile.isEmpty()) {
                if (existing != null && existing.getPhotoPath() != null) {
                    fileStorageService.deleteFile(existing.getPhotoPath());
                }
                String stored = fileStorageService.storeFile(photoFile, "victims");
                victim.setPhotoPath(stored);
            } else if (existing != null) {
                victim.setPhotoPath(existing.getPhotoPath());
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to store image. Please try again.");
            model.addAttribute("victim", victim);
            return "victim/add-victim";
        }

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
        victimRepository.findById(id).ifPresent(victim -> {
            fileStorageService.deleteFile(victim.getPhotoPath());
            victimRepository.delete(victim);
        });
        return "redirect:/victim/list";
    }
}

