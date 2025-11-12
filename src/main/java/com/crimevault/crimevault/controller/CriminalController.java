package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.model.Criminal;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.repository.CriminalRepository;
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
public class CriminalController {

    @Autowired
    private CriminalRepository criminalRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private SearchService searchService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/criminals")
    public String listCriminals(@RequestParam(value = "name", required = false) String name,
                                @RequestParam(value = "crimeType", required = false) String crimeType,
                                @RequestParam(value = "caseId", required = false) Long caseId,
                                Model model) {
        List<Criminal> criminals = searchService.searchCriminals(name, crimeType, caseId);
        List<CrimeCase> cases = crimeCaseRepository.findAll();

        model.addAttribute("criminals", criminals);
        model.addAttribute("cases", cases);
        model.addAttribute("nameFilter", name);
        model.addAttribute("crimeTypeFilter", crimeType);
        model.addAttribute("caseFilter", caseId);
        return "criminal-list";
    }

    @GetMapping("/criminals/add")
    public String showAddForm(Model model) {
        model.addAttribute("criminal", new Criminal());
        return "criminal-form";
    }

    @PostMapping("/criminals/save")
    public String saveCriminal(@ModelAttribute("criminal") Criminal criminal,
                               @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
                               Model model) {
        Criminal existing = null;
        if (criminal.getId() != null) {
            existing = criminalRepository.findById(criminal.getId()).orElse(null);
        }

        try {
            if (photoFile != null && !photoFile.isEmpty()) {
                if (existing != null && existing.getPhotoPath() != null) {
                    fileStorageService.deleteFile(existing.getPhotoPath());
                }
                String stored = fileStorageService.storeFile(photoFile, "criminals");
                criminal.setPhotoPath(stored);
            } else if (existing != null) {
                criminal.setPhotoPath(existing.getPhotoPath());
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to store photo. Please try again.");
            model.addAttribute("criminal", criminal);
            return "criminal-form";
        }

        criminalRepository.save(criminal);
        return "redirect:/criminals";
    }

    @GetMapping("/criminals/edit/{id}")
    public String editCriminal(@PathVariable Long id, Model model) {
        Criminal criminal = criminalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid criminal ID: " + id));
        model.addAttribute("criminal", criminal);
        return "criminal-form";
    }

    @GetMapping("/criminals/delete/{id}")
    public String deleteCriminal(@PathVariable Long id) {
        criminalRepository.findById(id).ifPresent(criminal -> {
            fileStorageService.deleteFile(criminal.getPhotoPath());
            criminalRepository.delete(criminal);
        });
        return "redirect:/criminals";
    }
}
