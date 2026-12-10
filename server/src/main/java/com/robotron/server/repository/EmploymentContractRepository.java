package com.robotron.server.repository;

import com.robotron.server.model.EmploymentContract;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmploymentContractRepository extends JpaRepository<EmploymentContract, Long> {

    List<EmploymentContract> findByActiveTrue();

    List<EmploymentContract> findByActiveFalse();

    boolean existsByContractNumberIgnoreCase(String contractNumber);

    Optional<EmploymentContract> findByEmployeeIdAndActiveTrue(Long employeeId);
}
