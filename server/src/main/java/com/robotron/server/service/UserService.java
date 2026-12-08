package com.robotron.server.service;

import com.robotron.server.repository.UserRepository;
import com.robotron.server.repository.OrderRepository;
import com.robotron.server.repository.RoleRepository;
import com.robotron.server.dto.user.UserResponse;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.model.User;
import com.robotron.server.mapper.UserMapper;
import com.robotron.server.model.Role;

import java.time.LocalDateTime;

import com.robotron.server.security.permissions.SecurityRoles;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrderRepository orderRepository;
    private final EmailService emailService;


    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            OrderRepository orderRepository,
            EmailService emailService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.orderRepository = orderRepository;
        this.emailService = emailService;
    }

    
    public List<UserResponse> getAllUsers() {

        List<User> rawUsers =
                userRepository.findAll();

        List<UserResponse> mappedUsers =
                new ArrayList<>();

        for (User u : rawUsers) {

                boolean hasOrders =
                        orderRepository.existsByUser(
                                u
                        );

                boolean canDelete =
                        !hasOrders
                        &&
                        u.getAnonymizedAt() == null;

                mappedUsers.add(

                        UserMapper.toResponse(
                                u,
                                canDelete
                        )

                );

        }

        return mappedUsers;

        }

    public void blockUser(
            Long userId
    ) {

        var userOpt =
                userRepository.findById(
                        userId
                );

        if (userOpt.isEmpty()) {

            throw new NotFoundException(
                    "Benutzer nicht gefunden."
            );
        }

        User user =
                userOpt.get();

        user.setActive(
                false
        );

        userRepository.save(
                user
        );
    }

    public void unblockUser(
            Long userId
    ) {

        var userOpt =
                userRepository.findById(
                        userId
                );

        if (userOpt.isEmpty()) {

            throw new NotFoundException(
                    "Benutzer nicht gefunden."
            );
        }

        User user =
                userOpt.get();

        user.setActive(
                true
        );

        userRepository.save(
                user
        );
    }

    public void changeUserRole(
            Long userId,
            String newRoleName,
            boolean isDirector
    ) {

        var userOpt =
                userRepository.findById(
                        userId
                );

        if (userOpt.isEmpty()) {

            throw new NotFoundException(
                    "Benutzer nicht gefunden."
            );
        }

        User user =
                userOpt.get();

        String targetUserCurrentRole =
                user.getRoles()
                        .stream()
                        .findFirst()
                        .map(Role::getName)
                        .orElse("");

        if (
                SecurityRoles.DIRECTOR.equals(
                        targetUserCurrentRole
                )
                        && !SecurityRoles.DIRECTOR.equals(
                        newRoleName
                )
        ) {

            long directorCount =
                    userRepository.findAll()
                            .stream()
                            .filter(
                                    u ->
                                            u.getRoles()
                                                    .stream()
                                                    .anyMatch(
                                                            r ->
                                                                    SecurityRoles.DIRECTOR.equals(
                                                                            r.getName()
                                                                    )
                                                    )
                            )
                            .count();

            if (directorCount <= 1) {

                throw new BusinessException(
                        "Der letzte Generaldirektor darf seine Rolle nicht verlieren!"
                );
            }
        }

        if (
                SecurityRoles.ADMIN.equals(
                        targetUserCurrentRole
                )
                        || SecurityRoles.DIRECTOR.equals(
                        targetUserCurrentRole
                )
        ) {

            if (!isDirector) {

                throw new SecurityException(
                        "Nur der Generaldirektor darf Systemrollen manipulieren!"
                );
            }
        }

        var roleOpt =
                roleRepository.findByName(
                        newRoleName
                );

        if (roleOpt.isEmpty()) {

            throw new NotFoundException(
                    "Die angeforderte Rolle existiert nicht im System!"
            );
        }

        user.setRoles(
                new java.util.HashSet<>(
                        java.util.List.of(
                                roleOpt.get()
                        )
                )
        );

        userRepository.save(
                user
        );
    }

    public void deleteUser(
            Long userId,
            boolean isDirector
    ) {

        var userOpt =
                userRepository.findById(
                        userId
                );

        if (userOpt.isEmpty()) {

            throw new NotFoundException(
                    "Benutzer nicht gefunden."
            );
        }

        User user =
                userOpt.get();

        String targetRole =
                user.getRoles()
                        .stream()
                        .findFirst()
                        .map(Role::getName)
                        .orElse("");

        if (
                SecurityRoles.DIRECTOR.equals(
                        targetRole
                )
        ) {

            long directorCount =
                    userRepository.findAll()
                            .stream()
                            .filter(
                                    u ->
                                            u.getRoles()
                                                    .stream()
                                                    .anyMatch(
                                                            r ->
                                                                    SecurityRoles.DIRECTOR.equals(
                                                                            r.getName()
                                                                    )
                                                    )
                            )
                            .count();

            if (directorCount <= 1) {

                throw new BusinessException(
                        "Der letzte Generaldirektor darf nicht gelöscht werden!"
                );
            }
        }

        if (
                (
                        SecurityRoles.ADMIN.equals(
                                targetRole
                        )
                                || SecurityRoles.DIRECTOR.equals(
                                targetRole
                        )
                )
                        && !isDirector
        ) {

            throw new SecurityException(
                    "Nur der Generaldirektor darf Systemrollen löschen."
            );
        }

        boolean hasOrders =
                orderRepository.existsByUser(
                        user
                );

        if (hasOrders) {

        throw new BusinessException(

                "Benutzer besitzt Bestellungen oder Rechnungen. Verwenden Sie DSGVO-Anonymisierung."

        );

        }

        userRepository.delete(
                user
        );
    }

    public void anonymizeUser(
            Long userId
    ) {

        User user =
                userRepository
                        .findById(
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new NotFoundException(
                                                "User not found."
                                        )
                        );

        if (user.getAnonymizedAt() != null) {

            throw new BusinessException(
                    "User is already anonymized."
            );
        }

        String originalLogin =
                user.getLogin();

        String originalEmail =
                user.getEmail();

                try {

            emailService
                    .sendAnonymizationConfirmationEmail(
                            originalEmail
                    );

        } catch (Exception e) {

            log.error(
                    "DSGVO Mail konnte nicht versendet werden.",
                    e
            );

        }

        user.setLogin(
                "deleted-user-" + user.getId()
        );

        user.setEmail(
                "deleted-user-"
                        + user.getId()
                        + "@anonymized.local"
        );

        user.setVorname(
                null
        );

        user.setNachname(
                null
        );

        user.setCompanyName(
                null
        );

        user.setUstIdnr(
                null
        );

        user.setDefaultShippingAddress(
                null
        );

        user.setActive(
                false
        );

        user.setAnonymizedAt(
                LocalDateTime.now()
        );

        userRepository.save(
                user
        );

        log.warn(
                "[DSGVO] User anonymized | id={} | login={} | email={}",
                user.getId(),
                originalLogin,
                originalEmail
        );
    }

 
}