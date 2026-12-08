package com.robotron.server.security.permissions;

public final class SecurityPermissions {

    private SecurityPermissions() {}

    // ==================================================
    // USER MANAGEMENT
    // ==================================================

    public static final String USER_READ =
            "USER_READ";

    public static final String USER_CREATE =
            "USER_CREATE";

    public static final String USER_EDIT =
            "USER_EDIT";

    public static final String USER_DELETE =
            "USER_DELETE";

     public static final String USER_ANONYMIZE =
        "USER_ANONYMIZE";   

    public static final String USER_BLOCK =
            "USER_BLOCK";

    public static final String USER_UNBLOCK =
            "USER_UNBLOCK";

    // ==================================================
    // ROLE MANAGEMENT
    // ==================================================

    public static final String ROLE_READ =
            "ROLE_READ";

    public static final String ROLE_CREATE =
            "ROLE_CREATE";

    public static final String ROLE_EDIT =
            "ROLE_EDIT";

    public static final String ROLE_DELETE =
            "ROLE_DELETE";

    // ==================================================
    // PRODUCT MANAGEMENT
    // ==================================================

    public static final String PRODUCT_READ =
            "PRODUCT_READ";

    public static final String PRODUCT_CREATE =
            "PRODUCT_CREATE";

    public static final String PRODUCT_EDIT =
            "PRODUCT_EDIT";

    public static final String PRODUCT_DELETE =
            "PRODUCT_DELETE";

    public static final String PRODUCT_ARCHIVE =
            "PRODUCT_ARCHIVE";

    public static final String PRODUCT_RESTORE =
            "PRODUCT_RESTORE";

    public static final String PRODUCT_IMPORT =
            "PRODUCT_IMPORT";

    public static final String PRODUCT_EXPORT =
            "PRODUCT_EXPORT";

    // ==================================================
    // ORDER MANAGEMENT
    // ==================================================

    public static final String ORDER_READ =
            "ORDER_READ";

    public static final String ORDER_CREATE =
            "ORDER_CREATE";

    public static final String ORDER_EDIT =
            "ORDER_EDIT";

    public static final String ORDER_DELETE =
            "ORDER_DELETE";

    public static final String ORDER_ARCHIVE =
            "ORDER_ARCHIVE";

    public static final String ORDER_RESTORE =
            "ORDER_RESTORE";

    public static final String ORDER_APPROVE =
            "ORDER_APPROVE";

    public static final String ORDER_CANCEL =
            "ORDER_CANCEL";

    public static final String ORDER_EXPORT =
            "ORDER_EXPORT";

    // ORDER MANAGEMENT

    public static final String ORDER_SHIP =
        "ORDER_SHIP";

        public static final String INVOICE_READ =
                "INVOICE_READ";

        public static final String RETURN_CREATE =
                "RETURN_CREATE";

        public static final String RETURN_PROCESS =
                "RETURN_PROCESS";




    // ==================================================
    // CUSTOMER MANAGEMENT
    // ==================================================

    public static final String CUSTOMER_READ =
            "CUSTOMER_READ";

    public static final String CUSTOMER_CREATE =
            "CUSTOMER_CREATE";

    public static final String CUSTOMER_EDIT =
            "CUSTOMER_EDIT";

    public static final String CUSTOMER_DELETE =
            "CUSTOMER_DELETE";

    public static final String CUSTOMER_BLOCK =
            "CUSTOMER_BLOCK";

    public static final String CUSTOMER_UNBLOCK =
            "CUSTOMER_UNBLOCK";

    // ==================================================
    // WAREHOUSE
    // ==================================================

    public static final String WAREHOUSE_READ =
            "WAREHOUSE_READ";

    public static final String WAREHOUSE_CREATE =
            "WAREHOUSE_CREATE";

    public static final String WAREHOUSE_EDIT =
            "WAREHOUSE_EDIT";

    public static final String WAREHOUSE_DELETE =
            "WAREHOUSE_DELETE";

    // ==================================================
    // REPORTING
    // ==================================================

    public static final String REPORT_VIEW =
            "REPORT_VIEW";

    public static final String REPORT_EXPORT =
            "REPORT_EXPORT";

    // ==================================================
    // DASHBOARD / AUDIT
    // ==================================================

    public static final String DASHBOARD_VIEW =
            "DASHBOARD_VIEW";

    public static final String AUDIT_VIEW =
            "AUDIT_VIEW";

    public static final String SYSTEM_SETTINGS =
            "SYSTEM_SETTINGS";

    public static final String SYSTEM_AUDIT =
            "SYSTEM_AUDIT";

    // ==================================================
    // DEPARTMENTS
    // ==================================================

    public static final String DEPARTMENT_READ =
            "DEPARTMENT_READ";

    public static final String DEPARTMENT_CREATE =
            "DEPARTMENT_CREATE";

    public static final String DEPARTMENT_EDIT =
            "DEPARTMENT_EDIT";

    public static final String DEPARTMENT_ARCHIVE =
            "DEPARTMENT_ARCHIVE";

    public static final String DEPARTMENT_RESTORE =
            "DEPARTMENT_RESTORE";

    public static final String DEPARTMENT_DELETE =
            "DEPARTMENT_DELETE";

    // ==================================================
    // EMPLOYEES
    // ==================================================

    public static final String EMPLOYEE_READ =
            "EMPLOYEE_READ";

    public static final String EMPLOYEE_CREATE =
            "EMPLOYEE_CREATE";

    public static final String EMPLOYEE_EDIT =
            "EMPLOYEE_EDIT";

    public static final String EMPLOYEE_ARCHIVE =
            "EMPLOYEE_ARCHIVE";

    public static final String EMPLOYEE_RESTORE =
            "EMPLOYEE_RESTORE";

    public static final String EMPLOYEE_DELETE =
            "EMPLOYEE_DELETE";

    // ==================================================
    // CONTRACTS
    // ==================================================

    public static final String CONTRACT_READ =
            "CONTRACT_READ";

    public static final String CONTRACT_CREATE =
            "CONTRACT_CREATE";

    public static final String CONTRACT_EDIT =
            "CONTRACT_EDIT";

    public static final String CONTRACT_ARCHIVE =
            "CONTRACT_ARCHIVE";

    public static final String CONTRACT_RESTORE =
            "CONTRACT_RESTORE";

    public static final String CONTRACT_DELETE =
            "CONTRACT_DELETE";

    // ==================================================
    // DEVICES
    // ==================================================

    public static final String DEVICE_READ =
            "DEVICE_READ";

    public static final String DEVICE_CREATE =
            "DEVICE_CREATE";

    public static final String DEVICE_EDIT =
            "DEVICE_EDIT";

    public static final String DEVICE_ARCHIVE =
            "DEVICE_ARCHIVE";

    public static final String DEVICE_RESTORE =
            "DEVICE_RESTORE";

    public static final String DEVICE_DELETE =
            "DEVICE_DELETE";

    // ==================================================
    // LICENSES
    // ==================================================

    public static final String LICENSE_READ =
            "LICENSE_READ";

    public static final String LICENSE_CREATE =
            "LICENSE_CREATE";

    public static final String LICENSE_EDIT =
            "LICENSE_EDIT";

    public static final String LICENSE_ARCHIVE =
            "LICENSE_ARCHIVE";

    public static final String LICENSE_RESTORE =
            "LICENSE_RESTORE";

    public static final String LICENSE_DELETE =
            "LICENSE_DELETE";

    // ==================================================
    // DEVICE ASSIGNMENTS
    // ==================================================

    public static final String ASSIGNMENT_READ =
            "ASSIGNMENT_READ";

    public static final String ASSIGNMENT_CREATE =
            "ASSIGNMENT_CREATE";

    public static final String ASSIGNMENT_RETURN =
            "ASSIGNMENT_RETURN";

    public static final String ASSIGNMENT_CANCEL =
            "ASSIGNMENT_CANCEL";

    // ==================================================
    // LICENSE ASSIGNMENTS
    // ==================================================

    public static final String LICENSE_ASSIGNMENT_READ =
            "LICENSE_ASSIGNMENT_READ";

    public static final String LICENSE_ASSIGNMENT_CREATE =
            "LICENSE_ASSIGNMENT_CREATE";

    public static final String LICENSE_ASSIGNMENT_REVOKE =
            "LICENSE_ASSIGNMENT_REVOKE";

    public static final String LICENSE_ASSIGNMENT_TRANSFER =
            "LICENSE_ASSIGNMENT_TRANSFER";

        // ==================================================
        // CATEGORIES
        // ==================================================

        public static final String CATEGORY_READ =
                "CATEGORY_READ";

        public static final String CATEGORY_CREATE =
                "CATEGORY_CREATE";

        public static final String CATEGORY_EDIT =
                "CATEGORY_EDIT";

        public static final String CATEGORY_ARCHIVE =
                "CATEGORY_ARCHIVE";

        public static final String CATEGORY_RESTORE =
                "CATEGORY_RESTORE";

        public static final String CATEGORY_DELETE =
                "CATEGORY_DELETE";

        public static final String EMPLOYEE_ACCOUNT_CREATE =
        "EMPLOYEE_ACCOUNT_CREATE";

        public static final String EMPLOYEE_ACCOUNT_LOCK =
                "EMPLOYEE_ACCOUNT_LOCK";

        public static final String EMPLOYEE_ACCOUNT_UNLOCK =
                "EMPLOYEE_ACCOUNT_UNLOCK";

        public static final String EMPLOYEE_ACCOUNT_RESET_PASSWORD =
                "EMPLOYEE_ACCOUNT_RESET_PASSWORD";

        public static final String EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE =
                "EMPLOYEE_ACCOUNT_FORCE_PASSWORD_CHANGE";

        public static final String EMPLOYEE_ACCOUNT_UNLINK =
                "EMPLOYEE_ACCOUNT_UNLINK";
}