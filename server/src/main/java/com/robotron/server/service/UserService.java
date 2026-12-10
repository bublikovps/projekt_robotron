package com.robotron.server.service;

import com.robotron.server.dto.admin.UserPermissionResponse;
import com.robotron.server.dto.admin.UserPermissionUpdateRequest;
import com.robotron.server.dto.user.UserResponse;
import com.robotron.server.exception.BusinessException;
import com.robotron.server.exception.NotFoundException;
import com.robotron.server.mapper.UserMapper;
import com.robotron.server.model.Permission;
import com.robotron.server.model.Role;
import com.robotron.server.model.User;
import com.robotron.server.model.UserPermissionOverride;
import com.robotron.server.model.enums.PermissionOverrideEffect;
import com.robotron.server.repository.OrderRepository;
import com.robotron.server.repository.PermissionRepository;
import com.robotron.server.repository.RoleRepository;
import com.robotron.server.repository.UserPermissionOverrideRepository;
import com.robotron.server.repository.UserRepository;
import com.robotron.server.security.permissions.SecurityRoles;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final OrderRepository orderRepository;
    private final EmailService emailService;
    private final PermissionRepository permissionRepository;
    private final UserPermissionOverrideRepository overrideRepository;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            OrderRepository orderRepository,
            EmailService emailService
    ) {
        this(userRepository, roleRepository, orderRepository, emailService, null, null);
    }

    @Autowired
    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            OrderRepository orderRepository,
            EmailService emailService,
            PermissionRepository permissionRepository,
            UserPermissionOverrideRepository overrideRepository
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.orderRepository = orderRepository;
        this.emailService = emailService;
        this.permissionRepository = permissionRepository;
        this.overrideRepository = overrideRepository;
    }

    public List<UserResponse> getAllUsers() {
        List<User> rawUsers = userRepository.findAll();
        List<UserResponse> mappedUsers = new ArrayList<>();

        for (User u : rawUsers) {
            boolean hasOrders = orderRepository.existsByUser(u);
            boolean canDelete = !hasOrders && u.getAnonymizedAt() == null;
            mappedUsers.add(UserMapper.toResponse(u, canDelete));
        }

        return mappedUsers;
    }

    public void blockUser(Long userId) {
        User target = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(target, isCurrentUserDirector(), false);

        if (isDirectorUser(target) && countActiveDirectors() <= 1) {
            throw new BusinessException("Der letzte aktive Generaldirektor darf nicht gesperrt werden!");
        }

        target.setActive(false);
        userRepository.save(target);
    }

    public void unblockUser(Long userId) {
        User target = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(target, isCurrentUserDirector(), false);

        target.setActive(true);
        userRepository.save(target);
    }

    public void changeUserRole(Long userId, String newRoleName, boolean isDirector) {
        User user = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(user, isDirector, true);

        String targetUserCurrentRole = extractPrimaryRole(user);

        if (SecurityRoles.DIRECTOR.equals(newRoleName) && !isDirector) {
            throw new SecurityException("Nur der Generaldirektor darf die Rolle Director zuweisen!");
        }

        if (SecurityRoles.DIRECTOR.equals(targetUserCurrentRole) && !SecurityRoles.DIRECTOR.equals(newRoleName)) {
            if (countActiveDirectors() <= 1) {
                throw new BusinessException("Der letzte Generaldirektor darf seine Rolle nicht verlieren!");
            }
        }

        Role newRole = roleRepository.findByName(newRoleName)
                .orElseThrow(() -> new NotFoundException("Die angeforderte Rolle existiert nicht im System!"));

        user.setRoles(new HashSet<>(List.of(newRole)));
        userRepository.save(user);
    }

    public void deleteUser(Long userId, boolean isDirector) {
        User user = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(user, isDirector, false);

        if (isDirectorUser(user) && countActiveDirectors() <= 1) {
            throw new BusinessException("Der letzte Generaldirektor darf nicht gelöscht werden!");
        }

        if (orderRepository.existsByUser(user)) {
            throw new BusinessException("Benutzer besitzt Bestellungen oder Rechnungen. Verwenden Sie DSGVO-Anonymisierung.");
        }

        userRepository.delete(user);
    }

    public void anonymizeUser(Long userId) {
        User user = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(user, isCurrentUserDirector(), false);

        if (isDirectorUser(user) && countActiveDirectors() <= 1) {
            throw new BusinessException("Der letzte Generaldirektor darf nicht anonymisiert werden!");
        }

        if (user.getAnonymizedAt() != null) {
            throw new BusinessException("User is already anonymized.");
        }

        String originalLogin = user.getLogin();
        String originalEmail = user.getEmail();

        try {
            emailService.sendAnonymizationConfirmationEmail(originalEmail);
        } catch (Exception e) {
            log.error("DSGVO Mail konnte nicht versendet werden.", e);
        }

        user.setLogin("deleted-user-" + user.getId());
        user.setEmail("deleted-user-" + user.getId() + "@anonymized.local");
        user.setVorname(null);
        user.setNachname(null);
        user.setCompanyName(null);
        user.setUstIdnr(null);
        user.setDefaultShippingAddress(null);
        user.setActive(false);
        user.setAnonymizedAt(LocalDateTime.now());

        userRepository.save(user);

        log.warn("[DSGVO] User anonymized | id={} | login={} | email={}", user.getId(), originalLogin, originalEmail);
    }

    public List<UserPermissionResponse> getUserPermissions(Long userId) {
        User user = findUserOrThrow(userId);

        Set<Long> inheritedIds = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getId)
                .collect(Collectors.toSet());

        Map<Long, PermissionOverrideEffect> overridesByPermId = overrideRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(
                        o -> o.getPermission().getId(),
                        UserPermissionOverride::getEffect,
                        (a, b) -> b
                ));

        return permissionRepository.findAll().stream()
                .sorted(Comparator.comparing(Permission::getName))
                .map(perm -> {
                    boolean inherited = inheritedIds.contains(perm.getId());
                    PermissionOverrideEffect effect = overridesByPermId.get(perm.getId());
                    boolean effective = effect == PermissionOverrideEffect.GRANT
                            || (effect == null && inherited);

                    return new UserPermissionResponse(
                            perm.getId(),
                            perm.getName(),
                            perm.getDescription(),
                            inherited,
                            effect != null ? effect.name() : null,
                            effective
                    );
                })
                .toList();
    }

    @Transactional
    public void updateUserPermissions(Long userId, UserPermissionUpdateRequest request) {
        User target = findUserOrThrow(userId);
        enforceHierarchyAndSelfProtection(target, isCurrentUserDirector(), true);

        List<Permission> allPermissions = permissionRepository.findAll();
        Map<Long, Permission> permById = allPermissions.stream()
                .collect(Collectors.toMap(Permission::getId, p -> p));
        Map<String, Permission> permByName = allPermissions.stream()
                .collect(Collectors.toMap(Permission::getName, p -> p));

        Set<Long> inheritedIds = target.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getId)
                .collect(Collectors.toSet());

        Map<Long, PermissionOverrideEffect> desiredEffects = new HashMap<>();
        if (request != null && request.getOverrides() != null) {
            for (UserPermissionUpdateRequest.PermissionOverrideItem item : request.getOverrides()) {
                if (item.getPermissionId() == null || !permById.containsKey(item.getPermissionId())) {
                    continue;
                }
                                if ("GRANT".equalsIgnoreCase(item.getEffect())) {
                    desiredEffects.put(item.getPermissionId(), PermissionOverrideEffect.GRANT);
                } else if ("DENY".equalsIgnoreCase(item.getEffect())) {
                    desiredEffects.put(item.getPermissionId(), PermissionOverrideEffect.DENY);
                }
            }
        }

        // Konsistenzpruefung: Keine Schreibrechte ohne zugehoeriges *_READ-Recht
        Set<String> effectiveNames = new HashSet<>();
        for (Permission p : allPermissions) {
            PermissionOverrideEffect eff = desiredEffects.get(p.getId());
            boolean isEffective = eff == PermissionOverrideEffect.GRANT || (eff == null && inheritedIds.contains(p.getId()));
            if (isEffective) {
                effectiveNames.add(p.getName());
            }
        }

        for (Permission p : allPermissions) {
            String readPermName = resolveRequiredReadPermission(p.getName());
            if (readPermName != null && effectiveNames.contains(p.getName()) && !effectiveNames.contains(readPermName)) {
                Permission readPerm = permByName.get(readPermName);
                if (readPerm != null && desiredEffects.get(readPerm.getId()) == PermissionOverrideEffect.DENY) {
                    desiredEffects.put(p.getId(), PermissionOverrideEffect.DENY);
                    effectiveNames.remove(p.getName());
                } else if (readPerm != null) {
                    desiredEffects.put(readPerm.getId(), PermissionOverrideEffect.GRANT);
                    effectiveNames.add(readPermName);
                }
            }
        }

        overrideRepository.deleteByUserId(userId);
        overrideRepository.flush();

        List<UserPermissionOverride> toSave = new ArrayList<>();
        for (Map.Entry<Long, PermissionOverrideEffect> entry : desiredEffects.entrySet()) {
            Long permId = entry.getKey();
            PermissionOverrideEffect effect = entry.getValue();
            boolean inherited = inheritedIds.contains(permId);

            if (effect == PermissionOverrideEffect.GRANT && !inherited) {
                toSave.add(new UserPermissionOverride(target, permById.get(permId), PermissionOverrideEffect.GRANT));
            } else if (effect == PermissionOverrideEffect.DENY && inherited) {
                toSave.add(new UserPermissionOverride(target, permById.get(permId), PermissionOverrideEffect.DENY));
            }
        }

        if (!toSave.isEmpty()) {
            overrideRepository.saveAll(toSave);
        }
    }

    private String resolveRequiredReadPermission(String permissionName) {
        if (permissionName == null || permissionName.endsWith("_READ") || permissionName.endsWith("_VIEW")) {
            return null;
        }
        if (permissionName.startsWith("EMPLOYEE_ACCOUNT_")) {
            return "EMPLOYEE_READ";
        }
        int lastUnderscore = permissionName.lastIndexOf('_');
        if (lastUnderscore <= 0) {
            return null;
        }
        String prefix = permissionName.substring(0, lastUnderscore);
        if ("RETURN".equals(prefix)) {
            return "ORDER_READ";
        }
        return prefix + "_READ";
    }

    private User findUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Benutzer nicht gefunden."));
    }

    private String extractPrimaryRole(User user) {
        return user.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .orElse("");
    }

    private boolean isDirectorUser(User user) {
        return user.getRoles().stream().anyMatch(r -> SecurityRoles.DIRECTOR.equals(r.getName()));
    }

    private boolean isAdminUser(User user) {
        return user.getRoles().stream().anyMatch(r -> SecurityRoles.ADMIN.equals(r.getName()));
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

    private void enforceHierarchyAndSelfProtection(User target, boolean actorIsDirector, boolean protectAdminTarget) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null && auth.getName().equals(target.getLogin())) {
            throw new BusinessException("Das eigene Benutzerkonto darf nicht selbst gesperrt, gelöscht oder verändert werden.");
        }

        if (isDirectorUser(target) && !actorIsDirector) {
            throw new SecurityException("Nur der Generaldirektor darf das Konto eines Generaldirektors bearbeiten.");
        }

        if (protectAdminTarget && isAdminUser(target) && !actorIsDirector) {
            throw new SecurityException("Nur der Generaldirektor darf Systemrollen oder Berechtigungen von Administratoren ändern.");
        }
    }
}


