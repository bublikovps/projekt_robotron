package com.robotron.server.dto.admin;

public class UserPermissionResponse {

    private Long id;
    private String name;
    private String description;
    private boolean inherited;
    private String overrideEffect;
    private boolean effective;

    public UserPermissionResponse() {
    }

    public UserPermissionResponse(
            Long id,
            String name,
            String description,
            boolean inherited,
            String overrideEffect,
            boolean effective
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.inherited = inherited;
        this.overrideEffect = overrideEffect;
        this.effective = effective;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isInherited() { return inherited; }
    public void setInherited(boolean inherited) { this.inherited = inherited; }

    public String getOverrideEffect() { return overrideEffect; }
    public void setOverrideEffect(String overrideEffect) { this.overrideEffect = overrideEffect; }

    public boolean isEffective() { return effective; }
    public void setEffective(boolean effective) { this.effective = effective; }
}
