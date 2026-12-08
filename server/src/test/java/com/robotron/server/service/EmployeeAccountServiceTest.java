package com.robotron.server.service;

import com.robotron.server.dto.employeeaccount.CreateEmployeeAccountRequest;
import com.robotron.server.model.Employee;
import com.robotron.server.model.Role;
import com.robotron.server.model.User;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.RoleRepository;
import com.robotron.server.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeAccountServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private EmployeeAccountService employeeAccountService;

    @Test
    void shouldCreateAccountForEmployee() {

        Employee employee =
        new Employee();

        employee.setEmail(
                "employee@test.de"
        );

        Role role =
                new Role();

        role.setName(
                "ROLE_MANAGER"
        );

        CreateEmployeeAccountRequest request =
                new CreateEmployeeAccountRequest();

        request.setLogin(
                "manager1"
        );

        request.setRole(
                "ROLE_MANAGER"
        );

        when(
                employeeRepository.findById(1L)
        ).thenReturn(
                Optional.of(employee)
        );

        when(
                roleRepository.findByName(
                        "ROLE_MANAGER"
                )
        ).thenReturn(
                Optional.of(role)
        );

        when(
                passwordEncoder.encode(any())
        ).thenReturn(
                "HASH"
        );

        when(
        userRepository.save(
                any(User.class)
        )
        ).thenAnswer(
        invocation -> invocation.getArgument(0)
        );

        employeeAccountService.createAccountForEmployee(
                1L,
                request
        );

        assertTrue(
                employee.isAccountCreated()
        );

        assertNotNull(
                employee.getUser()
        );

        verify(userRepository)
                .save(any(User.class));

    }

    @Test
    void shouldLockAccount() {

        User user =
                new User();

        user.setActive(true);

        Employee employee =
                new Employee();

        employee.setUser(user);

        when(
                employeeRepository.findById(1L)
        ).thenReturn(
                Optional.of(employee)
        );

        employeeAccountService.lockAccount(
                1L
        );

        assertFalse(
                user.isActive()
        );

    }

    @Test
    void shouldUnlockAccount() {

        User user =
                new User();

        user.setActive(false);

        Employee employee =
                new Employee();

        employee.setUser(user);

        when(
                employeeRepository.findById(1L)
        ).thenReturn(
                Optional.of(employee)
        );

        employeeAccountService.unlockAccount(
                1L
        );

        assertTrue(
                user.isActive()
        );

    }

    @Test
    void shouldForcePasswordChange() {

        User user =
                new User();

        user.setPasswordChangeRequired(false);

        Employee employee =
                new Employee();

        employee.setUser(user);

        when(
                employeeRepository.findById(1L)
        ).thenReturn(
                Optional.of(employee)
        );

        employeeAccountService.forcePasswordChange(
                1L
        );

        assertTrue(
                user.isPasswordChangeRequired()
        );

    }

    @Test
    void shouldUnlinkAccount() {

        User user =
                new User();

        Employee employee =
                new Employee();

        employee.setUser(user);

        employee.setAccountCreated(true);

        when(
                employeeRepository.findById(1L)
        ).thenReturn(
                Optional.of(employee)
        );

        employeeAccountService.unlinkAccount(
                1L
        );

        assertNull(
                employee.getUser()
        );

        assertFalse(
                employee.isAccountCreated()
        );

    }

}