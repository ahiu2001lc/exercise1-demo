package com.example.identity_service.entities.permission;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionApiResourceId implements Serializable {
    @Column(name = "permission_id")
    private String permissionId;

    @Column(name = "api_resource_id")
    private String apiResourceId;

    public String getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(String permissionId) {
        this.permissionId = permissionId;
    }

    public String getApiResourceId() {
        return apiResourceId;
    }

    public void setApiResourceId(String apiResourceId) {
        this.apiResourceId = apiResourceId;
    }
}

