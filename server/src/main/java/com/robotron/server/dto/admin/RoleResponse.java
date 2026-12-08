package com.robotron.server.dto.admin;

public class RoleResponse {

    private Long id;

    private String name;

    private String description;

    private int permissionsCount;

    public RoleResponse(
            Long id,
            String name,
            String description,
            int permissionsCount
    ) {

        this.id = id;
        this.name = name;
        this.description = description;
        this.permissionsCount =
                permissionsCount;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPermissionsCount() {
        return permissionsCount;
    }
}