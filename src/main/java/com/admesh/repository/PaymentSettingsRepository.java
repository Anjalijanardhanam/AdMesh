package com.admesh.repository;

import com.admesh.model.PaymentSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentSettingsRepository
        extends JpaRepository<PaymentSettings, Long> {
}