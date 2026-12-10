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
import com.robotron.server.security.permissions.SecurityRoles;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private static final SecureRandom random = new SecureRandom();

    public EmployeeAccountService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public void createAccountForEmployee(Long employeeId, CreateEmployeeAccountRequest request) {
        if (SecurityRoles.DIRECTOR.equals(request.getRole()) && !isCurrentUserDirector()) {
            throw new SecurityException("Nur der Generaldirektor darf ein Konto mit der Rolle Director erstellen.");
        }

        Employee employee = findEmployeeOrThrow(employeeId);

        if (employee.getUser() != null) {
            throw new BusinessException("Für diesen Mitarbeiter existiert bereits ein Benutzerkonto.");
        }

        if (userRepository.findByLogin(request.getLogin()).isPresent()) {
            throw new BusinessException("Login existiert bereits.");
        }

        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new NotFoundException("Rolle nicht gefunden."));

        String temporaryPassword = generateRandomPassword(12);

        User user = new User();
        user.setLogin(request.getLogin().trim());
        user.setEmail(employee.getEmail().trim());
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setPasswordChangeRequired(true);
        user.setRoles(new HashSet<>(List.of(role)));

        User savedUser = userRepository.save(user);

        employee.setUser(savedUser);
        employee.setAccountCreated(true);
        employeeRepository.save(employee);

        try {
            emailService.sendPasswordResetEmail(
                    employee.getEmail(),
                    "Willkommen im System. Login: " + savedUser.getLogin() + " | Temporäres Passwort: " + temporaryPassword
            );
        } catch (Exception ignored) {
        }
    }

    public void lockAccount(Long employeeId) {
        Employee employee = findEmployeeOrThrow(employeeId);
        User user = requireLinkedUser(employee);
        enforceAccountHierarchyProtection(user);

        if (isDirectorUser(user) && countActiveDirectors() <= 1) {
            throw new BusinessException("Der letzte aktive Generaldirektor darf nicht gesperrt werden.");
        }

        user.setActive(false);
        userRepository.save(user);
    }

    public void unlockAccount(Long employeeId) {
        Employee employee = findEmployeeOrThrow(employeeId);
        User user = requireLinkedUser(employee);
        enforceAccountHierarchyProtection(user);

        user.setActive(true);
        userRepository.save(user);
    }

    public void forcePasswordChange(Long employeeId) {
        Employee employee = findEmployeeOrThrow(employeeId);
        User user = requireLinkedUser(employee);
        enforceAccountHierarchyProtection(user);

        user.setPasswordChangeRequired(true);
        userRepository.save(user);
    }

    public void unlinkAccount(Long employeeId) {
        Employee employee = findEmployeeOrThrow(employeeId);
        User user = requireLinkedUser(employee);
        enforceAccountHierarchyProtection(user);

        employee.setUser(null);
        employee.setAccountCreated(false);
        employeeRepository.save(employee);
    }

    public void resetPassword(Long employeeId) {
        Employee employee = findEmployeeOrThrow(employeeId);
        User user = requireLinkedUser(employee);
        enforceAccountHierarchyProtection(user);

        String temporaryPassword = generateRandomPassword(12);

        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setPasswordChangeRequired(true);
        userRepository.save(user);

        try {
            emailService.sendPasswordResetEmail(
                    user.getEmail(),
                    "Temporäres Passwort: " + temporaryPassword
            );
        } catch (Exception ignored) {
        }
    }

    private Employee findEmployeeOrThrow(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Mitarbeiter nicht gefunden."));
    }

    private User requireLinkedUser(Employee employee) {
        if (employee.getUser() == null) {
            throw new BusinessException("Kein Benutzerkonto vorhanden.");
        }
        return employee.getUser();
    }

    private boolean isDirectorUser(User user) {
        return user.getRoles().stream().anyMatch(r -> SecurityRoles.DIRECTOR.equals(r.getName()));
    }

    private long countActiveDirectors() {
        return userRepository.findAll().stream()
                .filter(u -> u.isActive() && u.getAnonymizedAt() == null && isDirectorUser(u))
                .count();
    }

    private boolean isCurrentUserDirector() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(a -> SecurityRoles.DIRECTOR.equals(a.getAuthority()));
    }

    private void enforceAccountHierarchyProtection(User target) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null && auth.getName().equals(target.getLogin())) {
            throw new BusinessException("Das eigene Benutzerkonto darf nicht selbst gesperrt oder verändert werden.");
        }
        if (isDirectorUser(target) && !isCurrentUserDirector()) {
            throw new SecurityException("Nur der Generaldirektor darf das Konto eines Generaldirektors bearbeiten.");
        }
    }

    private String generateRandomPassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PASSWORD_ALLOW_BASE.charAt(random.nextInt(PASSWORD_ALLOW_BASE.length())));
        }
        return sb.toString();
    }
}
