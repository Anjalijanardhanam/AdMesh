package com.admesh.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_settings")
public class PaymentSettings {

    @Id
    private Long id = 1L;

    private boolean paymentEnabled = false;

    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public boolean isPaymentEnabled() {
        return paymentEnabled;
    }

    public void setPaymentEnabled(boolean paymentEnabled) {
        this.paymentEnabled = paymentEnabled;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @PrePersist
    public void onCreate() {
        updatedAt = LocalDateTime.now();
    }
}