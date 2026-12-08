package com.robotron.server.dto.employeeaccount;

public class AccountActionResponse {

    private String message;

    public AccountActionResponse(
            String message
    ) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}