package com.robotron.server.repository;

import com.robotron.server.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    List<Employee> findByActiveTrue();

    List<Employee> findByActiveFalse();

    Optional<Employee> findByUserId(Long userId);

    boolean existsByEmployeeNumberIgnoreCase(String employeeNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDepartmentIdAndActiveTrue(Long departmentId);
}
