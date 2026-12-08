package com.robotron.server.dto.employeeaccount;

import jakarta.validation.constraints.NotBlank;

public class CreateEmployeeAccountRequest {

    @NotBlank(
            message = "Login darf nicht leer sein."
    )
    private String login;

    @NotBlank(
            message = "Rolle darf nicht leer sein."
    )
    private String role;

    public CreateEmployeeAccountRequest() {
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(
            String login
    ) {
        this.login = login;
    }

    public String getRole() {
        return role;
    }

    public void setRole(
            String role
    ) {
        this.role = role;
    }
}