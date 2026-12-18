package com.admesh.controller;

import com.admesh.model.AdmissionApplication;
import com.admesh.repository.AdmissionApplicationRepository;
import com.admesh.service.PaymentSettingsService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

@Controller
public class AdminController {

    private final AdmissionApplicationRepository applicationRepository;
    private final PaymentSettingsService paymentSettingsService;

    public AdminController(
            AdmissionApplicationRepository applicationRepository,
            PaymentSettingsService paymentSettingsService) {

        this.applicationRepository = applicationRepository;
        this.paymentSettingsService = paymentSettingsService;
    }

    @GetMapping("/admin/applications")
    public String viewApplications(Model model) {

        List<AdmissionApplication> applications =
                applicationRepository.findAllByOrderBySubmittedAtDesc();

        model.addAttribute("applications", applications);

        model.addAttribute(
                "paymentEnabled",
                paymentSettingsService.isPaymentEnabled()
        );

        long approvedCount = applications.stream()
                .filter(app -> "APPROVED".equals(app.getStatus()))
                .count();

        long paidCount = applications.stream()
                .filter(AdmissionApplication::isFeePaid)
                .count();

        long pendingPaymentCount = applications.stream()
                .filter(app -> "APPROVED".equals(app.getStatus()))
                .filter(app -> !app.isFeePaid())
                .count();

        model.addAttribute("approvedCount", approvedCount);
        model.addAttribute("paidCount", paidCount);
        model.addAttribute("pendingPaymentCount", pendingPaymentCount);

        return "admin-applications";
    }

    @PostMapping("/admin/payment/enable")
    public String enablePayments() {
        paymentSettingsService.setPaymentEnabled(true);
        return "redirect:/admin/applications";
    }

    @PostMapping("/admin/payment/disable")
    public String disablePayments() {
        paymentSettingsService.setPaymentEnabled(false);
        return "redirect:/admin/applications";
    }

    @PostMapping("/admin/applications/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        if (!status.equals("SUBMITTED") &&
                !status.equals("UNDER_REVIEW") &&
                !status.equals("DOCUMENT_VERIFIED") &&
                !status.equals("APPROVED") &&
                !status.equals("REJECTED")) {

            return "redirect:/admin/applications";
        }

        AdmissionApplication application =
                applicationRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        application.setStatus(status);
        applicationRepository.save(application);

        return "redirect:/admin/applications";
    }

    @GetMapping("/admin/merit-list")
    public String meritList(Model model) {

        List<AdmissionApplication> meritList =
                applicationRepository.findAll()
                        .stream()
                        .filter(app -> "APPROVED".equals(app.getStatus()))
                        .sorted(
                                Comparator.comparing(
                                        AdmissionApplication::getMarks,
                                        Comparator.nullsLast(
                                                Comparator.reverseOrder()
                                        )
                                )
                        )
                        .toList();

        model.addAttribute("meritList", meritList);

        return "merit-list";
    }
}