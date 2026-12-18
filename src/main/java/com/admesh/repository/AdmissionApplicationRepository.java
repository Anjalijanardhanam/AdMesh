package com.admesh.repository;

import com.admesh.model.AdmissionApplication;
import com.admesh.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdmissionApplicationRepository
        extends JpaRepository<AdmissionApplication, Long> {

    Optional<AdmissionApplication> findByApplicant(AppUser applicant);

    List<AdmissionApplication> findAllByOrderBySubmittedAtDesc();
}