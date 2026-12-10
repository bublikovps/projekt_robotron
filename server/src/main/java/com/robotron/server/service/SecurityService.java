package com.robotron.server.service;

import com.robotron.server.model.Permission;
import com.robotron.server.model.Role;
import com.robotron.server.model.User;
import com.robotron.server.model.UserPermissionOverride;
import com.robotron.server.model.enums.PermissionOverrideEffect;
import com.robotron.server.repository.UserPermissionOverrideRepository;
import com.robotron.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class SecurityService {

    private final UserRepository userRepository;
    private final UserPermissionOverrideRepository overrideRepository;

    public SecurityService(UserRepository userRepository) {
        this(userRepository, null);
    }

    @Autowired
    public SecurityService(
            UserRepository userRepository,
            UserPermissionOverrideRepository overrideRepository
    ) {
        this.userRepository = userRepository;
        this.overrideRepository = overrideRepository;
    }

    public Set<String> getPermissionsForUser(String login) {
        User user = userRepository.findByLogin(login).orElseThrow();
        return resolveAuthoritiesForUser(user);
    }

    public Optional<Set<String>> findActiveAuthoritiesByLogin(String login) {
        return userRepository.findByLogin(login)
                .filter(user -> user.isActive() && user.getAnonymizedAt() == null)
                .map(this::resolveAuthoritiesForUser);
    }

    public Set<String> resolveAuthoritiesForUser(User user) {
        Set<String> authorities = new HashSet<>();

        for (Role role : user.getRoles()) {
            authorities.add(role.getName());
            for (Permission permission : role.getPermissions()) {
                authorities.add(permission.getName());
            }
        }

        if (overrideRepository != null && user.getId() != null) {
            List<UserPermissionOverride> overrides = overrideRepository.findByUserId(user.getId());
            for (UserPermissionOverride override : overrides) {
                String permissionName = override.getPermission().getName();
                if (override.getEffect() == PermissionOverrideEffect.GRANT) {
                    authorities.add(permissionName);
                } else if (override.getEffect() == PermissionOverrideEffect.DENY) {
                    authorities.remove(permissionName);
                }
            }
        }

        return authorities;
    }
}
