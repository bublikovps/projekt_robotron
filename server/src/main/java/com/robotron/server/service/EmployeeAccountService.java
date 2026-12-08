package com.robotron.server.service;

import com.robotron.server.dto.employeeaccount.CreateEmployeeAccountRequest;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.model.Employee;
import com.robotron.server.model.Role;
import com.robotron.server.model.User;
import com.robotron.server.repository.EmployeeRepository;
import com.robotron.server.repository.RoleRepository;
import com.robotron.server.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.List;

@Service
public class EmployeeAccountService {

    private final EmployeeRepository employeeRepository;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;

    private final EmailService emailService;

    private static final String PASSWORD_ALLOW_BASE =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789@$!%*?&";

    private static final SecureRandom random =
            new SecureRandom();

    public EmployeeAccountService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {

        this.employeeRepository =
                employeeRepository;

        this.userRepository =
                userRepository;

        this.roleRepository =
                roleRepository;

        this.passwordEncoder =
                passwordEncoder;

        this.emailService =
                emailService;
    }

    public void createAccountForEmployee(
            Long employeeId,
            CreateEmployeeAccountRequest request
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() != null) {

            throw new BusinessException(
                    "Für diesen Mitarbeiter existiert bereits ein Benutzerkonto."
            );

        }

        if (
                userRepository
                        .findByLogin(
                                request.getLogin()
                        )
                        .isPresent()
        ) {

            throw new BusinessException(
                    "Login existiert bereits."
            );

        }

        Role role =
                roleRepository
                        .findByName(
                                request.getRole()
                        )
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Rolle nicht gefunden."
                                )
                        );

        String temporaryPassword =
                generateRandomPassword(
                        12
                );

        User user =
                new User();

        user.setLogin(
                request.getLogin().trim()
        );

        user.setEmail(
                employee.getEmail().trim()
        );

        user.setPasswordHash(
                passwordEncoder.encode(
                        temporaryPassword
                )
        );

        user.setPasswordChangeRequired(
                true
        );

        user.setRoles(
                new HashSet<>(
                        List.of(role)
                )
        );

        User savedUser =
                userRepository.save(
                        user
                );

        employee.setUser(
                savedUser
        );

        employee.setAccountCreated(
                true
        );

        employeeRepository.save(
                employee
        );

        try {

            emailService.sendPasswordResetEmail(

                    employee.getEmail(),

                    "Willkommen im System. Login: "
                            + savedUser.getLogin()
                            + " | Temporäres Passwort: "
                            + temporaryPassword

            );

        } catch (Exception ignored) {
        }

    }

    public void lockAccount(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() == null) {

            throw new BusinessException(
                    "Kein Benutzerkonto vorhanden."
            );

        }

        User user =
                employee.getUser();

        user.setActive(false);

        userRepository.save(user);

    }

    public void unlockAccount(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() == null) {

            throw new BusinessException(
                    "Kein Benutzerkonto vorhanden."
            );

        }

        User user =
                employee.getUser();

        user.setActive(true);

        userRepository.save(user);

    }

    public void forcePasswordChange(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() == null) {

            throw new BusinessException(
                    "Kein Benutzerkonto vorhanden."
            );

        }

        User user =
                employee.getUser();

        user.setPasswordChangeRequired(true);

        userRepository.save(user);

    }

    public void unlinkAccount(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() == null) {

            throw new BusinessException(
                    "Kein Benutzerkonto vorhanden."
            );

        }

        employee.setUser(null);

        employee.setAccountCreated(false);

        employeeRepository.save(employee);

    }

    private String generateRandomPassword(
            int length
    ) {

        StringBuilder sb =
                new StringBuilder(
                        length
                );

        for (int i = 0; i < length; i++) {

            int randomIndex =
                    random.nextInt(
                            PASSWORD_ALLOW_BASE.length()
                    );

            sb.append(
                    PASSWORD_ALLOW_BASE.charAt(
                            randomIndex
                    )
            );

        }

        return sb.toString();
    }

    public void resetPassword(
            Long employeeId
    ) {

        Employee employee =
                employeeRepository
                        .findById(employeeId)
                        .orElseThrow(
                                () -> new NotFoundException(
                                        "Mitarbeiter nicht gefunden."
                                )
                        );

        if (employee.getUser() == null) {

            throw new BusinessException(
                    "Kein Benutzerkonto vorhanden."
            );

        }

        User user =
                employee.getUser();

        String temporaryPassword =
                generateRandomPassword(
                        12
                );

        user.setPasswordHash(
                passwordEncoder.encode(
                        temporaryPassword
                )
        );

        user.setPasswordChangeRequired(
                true
        );

        userRepository.save(
                user
        );

        try {

            emailService.sendPasswordResetEmail(

                    user.getEmail(),

                    "Temporäres Passwort: "
                            + temporaryPassword

            );

        } catch (Exception ignored) {
        }

    }
}