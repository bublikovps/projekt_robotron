package com.robotron.server.dto.admin;

import java.util.Set;

public class RolePermissionUpdateRequest {

    private Set<Long> permissionIds;

    public Set<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(
            Set<Long> permissionIds
    ) {
        this.permissionIds = permissionIds;
    }

}