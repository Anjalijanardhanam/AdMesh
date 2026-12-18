package com.admesh.controller;

import com.admesh.model.AppUser;
import com.admesh.repository.UserRepository;
import com.admesh.repository.AdmissionApplicationRepository;
import com.admesh.service.PaymentSettingsService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final AdmissionApplicationRepository applicationRepository;
    private final PaymentSettingsService paymentSettingsService;

    public DashboardController(
            UserRepository userRepository,
            AdmissionApplicationRepository applicationRepository,
            PaymentSettingsService paymentSettingsService) {

        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.paymentSettingsService = paymentSettingsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        AppUser user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();

        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin/applications";
        }

        var application = applicationRepository
                .findByApplicant(user)
                .orElse(null);

        if (application == null
                || application.getCourse() == null
                || application.getCourse().isBlank()
                || application.getQualification() == null
                || application.getQualification().isBlank()
                || application.getMarks() == null) {

            return "redirect:/apply";
        }

        model.addAttribute("user", user);
        model.addAttribute("admission", application);

        model.addAttribute(
                "paymentEnabled",
                paymentSettingsService.isPaymentEnabled()
        );

        return "dashboard";
    }
}