package com.robotron.server.dto.admin;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
    description = "DTO für Rollenänderung eines bestehenden Benutzers"
)
public class RoleChangeRequest {

    @Schema(
        description = """
            Neue Benutzerrolle.

            Unterstützte Rollen:
            ROLE_CUSTOMER  - Customer Account
            ROLE_MANAGER   - Department Manager
            ROLE_ADMIN     - Identity and Access Administrator
            ROLE_DIRECTOR  - Executive Director
            """,
        example = "ROLE_MANAGER",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String newRoleName;

    public RoleChangeRequest() {
    }

    public String getNewRoleName() {
        return newRoleName;
    }

    public void setNewRoleName(String newRoleName) {
        this.newRoleName = newRoleName;
    }
}