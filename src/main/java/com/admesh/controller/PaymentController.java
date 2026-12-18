package com.admesh.controller;

import com.admesh.model.AppUser;
import com.admesh.model.AdmissionApplication;
import com.admesh.repository.UserRepository;
import com.admesh.repository.AdmissionApplicationRepository;
import com.admesh.service.PaymentSettingsService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
public class PaymentController {

    private final UserRepository userRepository;
    private final AdmissionApplicationRepository applicationRepository;
    private final PaymentSettingsService paymentSettingsService;

    public PaymentController(
            UserRepository userRepository,
            AdmissionApplicationRepository applicationRepository,
            PaymentSettingsService paymentSettingsService) {

        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.paymentSettingsService = paymentSettingsService;
    }

    @GetMapping("/payment")
    public String paymentPage(
            Authentication authentication,
            Model model) {

        AppUser user = getUser(authentication);

        AdmissionApplication application =
                applicationRepository.findByApplicant(user).orElse(null);

        if (application == null ||
                !"APPROVED".equals(application.getStatus())) {
            return "redirect:/dashboard";
        }

        if (application.isFeePaid()) {
            return "redirect:/admission-letter";
        }

        if (!paymentSettingsService.isPaymentEnabled()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("admission", application);

        return "payment";
    }

    @PostMapping("/payment/demo")
    public String completePayment(Authentication authentication) {

        AppUser user = getUser(authentication);

        AdmissionApplication application =
                applicationRepository.findByApplicant(user).orElse(null);

        if (application == null ||
                !"APPROVED".equals(application.getStatus())) {
            return "redirect:/dashboard";
        }

        if (!paymentSettingsService.isPaymentEnabled()) {
            return "redirect:/dashboard";
        }

        if (!application.isFeePaid()) {
            application.setFeePaid(true);
            application.setPaidAt(LocalDateTime.now());
            applicationRepository.save(application);
        }

        return "redirect:/admission-letter";
    }

    @GetMapping("/admission-letter")
    public String admissionLetter(
            Authentication authentication,
            Model model) {

        AppUser user = getUser(authentication);

        AdmissionApplication application =
                applicationRepository.findByApplicant(user).orElse(null);

        if (application == null ||
                !"APPROVED".equals(application.getStatus()) ||
                !application.isFeePaid()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("user", user);
        model.addAttribute("application", application);

        return "admission-letter";
    }

    private AppUser getUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow();
    }
}