package com.robotron.server.dto.employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class EmployeeDetailsResponse {

    private Long id;

    private String employeeNumber;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String department;

    private String position;

    private LocalDate hireDate;

    private boolean active;

    private AccountInfo account;

    private ContractInfo contract;

    private List<DeviceInfo> devices;

    private List<LicenseInfo> licenses;

    public EmployeeDetailsResponse(
            Long id,
            String employeeNumber,
            String firstName,
            String lastName,
            String email,
            String phone,
            String department,
            String position,
            LocalDate hireDate,
            boolean active,
            AccountInfo account,
            ContractInfo contract,
            List<DeviceInfo> devices,
            List<LicenseInfo> licenses
    ) {

        this.id = id;
        this.employeeNumber = employeeNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.position = position;
        this.hireDate = hireDate;
        this.active = active;

        this.account = account;
        this.contract = contract;

        this.devices = devices;
        this.licenses = licenses;
    }

    public Long getId() {
        return id;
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

    public String getDepartment() {
        return department;
    }

    public String getPosition() {
        return position;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public boolean isActive() {
        return active;
    }

    public AccountInfo getAccount() {
        return account;
    }

    public ContractInfo getContract() {
        return contract;
    }

    public List<DeviceInfo> getDevices() {
        return devices;
    }

    public List<LicenseInfo> getLicenses() {
        return licenses;
    }

    // =====================================================
    // ACCOUNT
    // =====================================================

    public static class AccountInfo {

        private Long userId;

        private String login;

        private String role;

        private boolean active;

        private boolean passwordChangeRequired;

        public AccountInfo(
                Long userId,
                String login,
                String role,
                boolean active,
                boolean passwordChangeRequired
        ) {

            this.userId = userId;
            this.login = login;
            this.role = role;
            this.active = active;
            this.passwordChangeRequired =
                    passwordChangeRequired;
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

        public boolean isActive() {
            return active;
        }

        public boolean isPasswordChangeRequired() {
            return passwordChangeRequired;
        }
    }

    // =====================================================
    // CONTRACT
    // =====================================================

    public static class ContractInfo {

        private String contractNumber;

        private String contractType;

        private Integer weeklyHours;

        private BigDecimal salary;

        private LocalDate startDate;

        private LocalDate endDate;

        public ContractInfo(
                String contractNumber,
                String contractType,
                Integer weeklyHours,
                BigDecimal salary,
                LocalDate startDate,
                LocalDate endDate
        ) {

            this.contractNumber =
                    contractNumber;

            this.contractType =
                    contractType;

            this.weeklyHours =
                    weeklyHours;

            this.salary =
                    salary;

            this.startDate =
                    startDate;

            this.endDate =
                    endDate;
        }

        public String getContractNumber() {
            return contractNumber;
        }

        public String getContractType() {
            return contractType;
        }

        public Integer getWeeklyHours() {
            return weeklyHours;
        }

        public BigDecimal getSalary() {
            return salary;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }
    }

    // =====================================================
    // DEVICES
    // =====================================================

    public static class DeviceInfo {

        private Long id;

        private String inventoryNumber;

        private String productName;

        private String status;

        private LocalDate assignedDate;

        public DeviceInfo(
                Long id,
                String inventoryNumber,
                String productName,
                String status,
                LocalDate assignedDate
        ) {

            this.id = id;
            this.inventoryNumber =
                    inventoryNumber;
            this.productName =
                    productName;
            this.status =
                    status;
            this.assignedDate =
                    assignedDate;
        }

        public Long getId() {
            return id;
        }

        public String getInventoryNumber() {
            return inventoryNumber;
        }

        public String getProductName() {
            return productName;
        }

        public String getStatus() {
            return status;
        }

        public LocalDate getAssignedDate() {
            return assignedDate;
        }
    }

    // =====================================================
    // LICENSES
    // =====================================================

    public static class LicenseInfo {

        private Long id;

        private String licenseNumber;

        private String softwareName;

        private String vendor;

        private LocalDate assignedDate;

        public LicenseInfo(
                Long id,
                String licenseNumber,
                String softwareName,
                String vendor,
                LocalDate assignedDate
        ) {

            this.id = id;
            this.licenseNumber =
                    licenseNumber;

            this.softwareName =
                    softwareName;

            this.vendor =
                    vendor;

            this.assignedDate =
                    assignedDate;
        }

        public Long getId() {
            return id;
        }

        public String getLicenseNumber() {
            return licenseNumber;
        }

        public String getSoftwareName() {
            return softwareName;
        }

        public String getVendor() {
            return vendor;
        }

        public LocalDate getAssignedDate() {
            return assignedDate;
        }
    }
}