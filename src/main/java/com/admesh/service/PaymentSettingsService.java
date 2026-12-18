package com.admesh.service;

import com.admesh.model.PaymentSettings;
import com.admesh.repository.PaymentSettingsRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentSettingsService {

    private final PaymentSettingsRepository repository;

    public PaymentSettingsService(PaymentSettingsRepository repository) {
        this.repository = repository;
    }

    public PaymentSettings getSettings() {
        return repository.findById(1L)
                .orElseGet(() -> repository.save(new PaymentSettings()));
    }

    public boolean isPaymentEnabled() {
        return getSettings().isPaymentEnabled();
    }

    public void setPaymentEnabled(boolean enabled) {
        PaymentSettings settings = getSettings();
        settings.setPaymentEnabled(enabled);
        repository.save(settings);
    }
}