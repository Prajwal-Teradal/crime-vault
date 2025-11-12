package com.crimevault.crimevault.controller;

import com.crimevault.crimevault.model.CourtHearing;
import com.crimevault.crimevault.model.CrimeCase;
import com.crimevault.crimevault.repository.CourtHearingRepository;
import com.crimevault.crimevault.repository.CrimeCaseRepository;
import com.crimevault.crimevault.service.FileStorageService;
import com.crimevault.crimevault.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/court")
public class CourtController {

    @Autowired
    private CourtHearingRepository courtHearingRepository;

    @Autowired
    private CrimeCaseRepository crimeCaseRepository;

    @Autowired
    private SearchService searchService;

    @Autowired
    private FileStorageService fileStorageService;

    @GetMapping("/list")
    public String listCourtHearings(@RequestParam(value = "caseId", required = false) Long caseId,
                                    @RequestParam(value = "status", required = false) String status,
                                    @RequestParam(value = "date", required = false) String date,
                                    Model model) {
        LocalDate hearingDate = (date == null || date.isBlank()) ? null : LocalDate.parse(date);
        List<CourtHearing> hearings = searchService.searchHearings(caseId, status, hearingDate);
        model.addAttribute("hearings", hearings);
        model.addAttribute("cases", crimeCaseRepository.findAll());
        model.addAttribute("caseFilter", caseId);
        model.addAttribute("statusFilter", status);
        model.addAttribute("dateFilter", date);
        return "court/list-court";
    }

    @GetMapping("/add")
    public String showAddForm(@RequestParam(value = "caseId", required = false) Long caseId,
                              Model model) {
        model.addAttribute("hearing", new CourtHearing());
        model.addAttribute("cases", crimeCaseRepository.findAll());
        model.addAttribute("selectedCaseId", caseId);
        return "court/add-court";
    }

    @PostMapping("/add")
    public String saveHearing(@ModelAttribute CourtHearing hearing,
                              @RequestParam(value = "caseId", required = false) Long caseId,
                              @RequestParam(value = "reportFile", required = false) MultipartFile reportFile,
                              Model model) {
        // Validate required case
        if (caseId == null || caseId <= 0) {
            model.addAttribute("uploadError", "Please select a crime case. This field is required.");
            model.addAttribute("hearing", hearing);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            return "court/add-court";
        }

        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));
        hearing.setCrimeCase(crimeCase);
        if (hearing.getCaseOutcome() == null || hearing.getCaseOutcome().isBlank()) {
            hearing.setCaseOutcome("Pending");
        }

        try {
            if (reportFile != null && !reportFile.isEmpty()) {
                String stored = fileStorageService.storeFile(reportFile, "hearings");
                hearing.setReportPath(stored);
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to upload hearing report.");
            model.addAttribute("hearing", hearing);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            model.addAttribute("selectedCaseId", caseId);
            return "court/add-court";
        }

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
                                @ModelAttribute CourtHearing formHearing,
                                @RequestParam(value = "caseId", required = false) Long caseId,
                                @RequestParam(value = "reportFile", required = false) MultipartFile reportFile,
                                Model model) {
        CourtHearing existing = courtHearingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid hearing ID: " + id));

        // Validate required case
        if (caseId == null || caseId <= 0) {
            model.addAttribute("uploadError", "Please select a crime case. This field is required.");
            model.addAttribute("hearing", existing);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            return "court/add-court";
        }

        CrimeCase crimeCase = crimeCaseRepository.findById(caseId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid case ID: " + caseId));

        existing.setCrimeCase(crimeCase);
        existing.setCourtName(formHearing.getCourtName());
        existing.setJudgeName(formHearing.getJudgeName());
        existing.setHearingDate(formHearing.getHearingDate());
        existing.setVerdict(formHearing.getVerdict());
        existing.setRemarks(formHearing.getRemarks());
        existing.setStatus(formHearing.getStatus());
        existing.setCaseOutcome(formHearing.getCaseOutcome() == null || formHearing.getCaseOutcome().isBlank()
                ? "Pending"
                : formHearing.getCaseOutcome());

        try {
            if (reportFile != null && !reportFile.isEmpty()) {
                fileStorageService.deleteFile(existing.getReportPath());
                String stored = fileStorageService.storeFile(reportFile, "hearings");
                existing.setReportPath(stored);
            }
        } catch (IOException e) {
            model.addAttribute("uploadError", "Failed to upload hearing report.");
            model.addAttribute("hearing", existing);
            model.addAttribute("cases", crimeCaseRepository.findAll());
            model.addAttribute("selectedCaseId", caseId);
            return "court/add-court";
        }

        courtHearingRepository.save(existing);
        return "redirect:/court/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteHearing(@PathVariable Long id) {
        courtHearingRepository.findById(id).ifPresent(hearing -> {
            fileStorageService.deleteFile(hearing.getReportPath());
            courtHearingRepository.delete(hearing);
        });
        return "redirect:/court/list";
    }
}

