package com.robotron.server.repository;

import com.robotron.server.model.SoftwareLicense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SoftwareLicenseRepository extends JpaRepository<SoftwareLicense, Long> {

    List<SoftwareLicense> findByActiveTrue();

    List<SoftwareLicense> findByActiveFalse();

    boolean existsByLicenseKey(String licenseKey);

    boolean existsByLicenseNumberIgnoreCase(String licenseNumber);
}
