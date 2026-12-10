package com.robotron.server.dto.admin;

import java.util.List;

public class UserPermissionUpdateRequest {

    public static class PermissionOverrideItem {
        private Long permissionId;
        private String effect;

        public Long getPermissionId() { return permissionId; }
        public void setPermissionId(Long permissionId) { this.permissionId = permissionId; }

        public String getEffect() { return effect; }
        public void setEffect(String effect) { this.effect = effect; }
    }

    private List<PermissionOverrideItem> overrides;

    public List<PermissionOverrideItem> getOverrides() { return overrides; }
    public void setOverrides(List<PermissionOverrideItem> overrides) { this.overrides = overrides; }
}
