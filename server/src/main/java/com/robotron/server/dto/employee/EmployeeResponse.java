package com.robotron.server.dto.employee;

public class EmployeeResponse {

    private Long id;

    private Long departmentId;

    private String departmentName;

    private String employeeNumber;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String position;

    private Long userId;

    private String login;

    private String role;

    private boolean accountCreated;

    private boolean passwordChangeRequired;

    private boolean active;

    public EmployeeResponse(
            Long id,
            Long departmentId,
            String departmentName,
            String employeeNumber,
            String firstName,
            String lastName,
            String email,
            String phone,
            String position,
            boolean active,

            Long userId,
            String login,
            String role,
            boolean accountCreated,
            boolean passwordChangeRequired
        
        ) {

        this.id = id;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.position = position;
        this.active = active;
        this.userId = userId;
        this.login = login;
        this.role = role;
        this.accountCreated = accountCreated;
        this.passwordChangeRequired = passwordChangeRequired;
    }

    public Long getId() {
        return id;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getEmployeeNumber() {
        return employeeNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    public Long getUserId() {
        return userId;
    }

    public String getLogin() {
        return login;
    }

    public String getRole() {
        return role;
    }

    public boolean isAccountCreated() {
        return accountCreated;
    }

    public boolean isPasswordChangeRequired() {
        return passwordChangeRequired;
    }
}