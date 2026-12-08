package com.robotron.server.mapper;

import com.robotron.server.dto.employee.EmployeeResponse;
import com.robotron.server.model.Employee;

public class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(
            Employee employee
    ) {

        Long userId = null;
        String login = null;
        String role = null;
        boolean passwordChangeRequired = false;

        if (employee.getUser() != null) {

            userId =
                    employee.getUser().getId();

            login =
                    employee.getUser().getLogin();

            role =
                    employee.getUser()
                            .getRoles()
                            .stream()
                            .findFirst()
                            .map(r -> r.getName())
                            .orElse(null);

            passwordChangeRequired =
                    employee.getUser()
                            .isPasswordChangeRequired();

        }

        return new EmployeeResponse(

                employee.getId(),

                employee.getDepartment().getId(),

                employee.getDepartment().getName(),

                employee.getEmployeeNumber(),

                employee.getFirstName(),

                employee.getLastName(),

                employee.getEmail(),

                employee.getPhone(),

                employee.getPosition(),

                employee.isActive(),

                userId,

                login,

                role,

                employee.isAccountCreated(),

                passwordChangeRequired

        );

    }

}