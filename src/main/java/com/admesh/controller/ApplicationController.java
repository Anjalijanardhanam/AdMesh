package com.admesh.controller;

import com.admesh.model.AdmissionApplication;
import com.admesh.model.AppUser;
import com.admesh.repository.AdmissionApplicationRepository;
import com.admesh.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class ApplicationController {

    private final UserRepository userRepository;
    private final AdmissionApplicationRepository applicationRepository;

    public ApplicationController(
            UserRepository userRepository,
            AdmissionApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/apply")
    public String showApplicationForm(
            Authentication authentication,
            Model model) {

        AppUser user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        var application = applicationRepository
                .findByApplicant(user)
                .orElse(null);

        if (application != null
                && application.getCourse() != null
                && !application.getCourse().isBlank()
                && application.getQualification() != null
                && !application.getQualification().isBlank()
                && application.getMarks() != null) {

            return "redirect:/dashboard";
        }

        model.addAttribute("user", user);

        return "apply";
    }

    @PostMapping("/apply")
    public String submitApplication(
            @RequestParam String course,
            @RequestParam String qualification,
            @RequestParam Double marks,
            @RequestParam String statement,
            @RequestParam("document") MultipartFile document,
            Authentication authentication,
            Model model) {

        AppUser user = getCurrentUser(authentication);

        // Find an existing application or create a new one
        AdmissionApplication application =
                applicationRepository.findByApplicant(user)
                        .orElseGet(AdmissionApplication::new);

        // Prevent resubmission of an already completed application
        if (application.getId() != null
                && application.getCourse() != null
                && !application.getCourse().isBlank()
                && application.getQualification() != null
                && !application.getQualification().isBlank()
                && application.getMarks() != null) {

            return "redirect:/dashboard";
        }

        if (marks == null || marks < 0 || marks > 100) {
            model.addAttribute("error", "Marks must be between 0 and 100.");
            model.addAttribute("user", user);
            return "apply";
        }

        if (document == null || document.isEmpty()) {
            model.addAttribute("error", "Please upload your document.");
            model.addAttribute("user", user);
            return "apply";
        }

        String originalName = document.getOriginalFilename();

        if (originalName == null ||
                !originalName.toLowerCase().matches(".*\\.(pdf|jpg|jpeg|png)$")) {

            model.addAttribute("error",
                    "Only PDF, JPG and PNG documents are allowed.");
            model.addAttribute("user", user);
            return "apply";
        }

        if (document.getSize() > 5 * 1024 * 1024) {
            model.addAttribute("error",
                    "Document size must be less than 5 MB.");
            model.addAttribute("user", user);
            return "apply";
        }

        try {
            Path uploadDirectory = Paths.get("uploads").toAbsolutePath();
            Files.createDirectories(uploadDirectory);

            String storedName = UUID.randomUUID() + "_" +
                    Paths.get(originalName).getFileName();

            Path filePath = uploadDirectory.resolve(storedName);

            Files.copy(document.getInputStream(), filePath);

            application.setApplicant(user);
            application.setCourse(course);
            application.setQualification(qualification);
            application.setMarks(marks);
            application.setStatement(statement);
            application.setDocumentFileName(originalName);
            application.setDocumentPath(storedName);
            application.setStatus("SUBMITTED");

            applicationRepository.save(application);

            return "redirect:/dashboard?submitted";

        } catch (Exception e) {
            e.printStackTrace();

            model.addAttribute("error",
                    "Unable to submit application. Please try again.");
            model.addAttribute("user", user);

            return "apply";
        }
    }

    private AppUser getCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}