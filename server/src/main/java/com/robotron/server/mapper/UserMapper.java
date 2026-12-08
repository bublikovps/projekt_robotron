package com.robotron.server.mapper;

import com.robotron.server.dto.user.UserResponse;
import com.robotron.server.model.Employee;
import com.robotron.server.model.Role;
import com.robotron.server.model.User;
import com.robotron.server.security.permissions.SecurityRoles;

public class UserMapper {

    private UserMapper() {
    }

    public static UserResponse toResponse(User user, boolean canDelete) {
        String role = user.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .orElse(SecurityRoles.CUSTOMER);

        Employee employee = user.getEmployee();

        return new UserResponse(
                user.getId(),
                user.getLogin(),
                user.getEmail(),
                role,
                user.isActive(),
                user.getCreatedAt(),
                user.getCustomerType() != null ? user.getCustomerType().name() : null,
                user.getCompanyName(),
                user.getUstIdnr(),
                user.getAccountBalance(),
                canDelete,
                user.getAnonymizedAt() != null,
                user.isPasswordChangeRequired(),
                employee != null ? employee.getId() : null,
                employee != null ? employee.getEmployeeNumber() : null,
                employee != null && employee.getDepartment() != null ? employee.getDepartment().getName() : null
        );
    }
}
