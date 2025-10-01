package com.example.identity_service.entities.permission;

import com.example.identity_service.entities.api.ApiResourceEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "permission_api_resource")
public class PermissionApiResourceEntity {
    @EmbeddedId
    private PermissionApiResourceId id;

    @ManyToOne
    @MapsId("permissionId")
    @JoinColumn(name = "permission_id", nullable = false)
    private PermissionEntity permission;

    @ManyToOne
    @MapsId("apiResourceId")
    @JoinColumn(name = "api_resource_id", nullable = false)
    private ApiResourceEntity apiResource;

    public PermissionApiResourceId getId() {
        return id;
    }

    public void setId(PermissionApiResourceId id) {
        this.id = id;
    }

    public PermissionEntity getPermission() {
        return permission;
    }

    public void setPermission(PermissionEntity permission) {
        this.permission = permission;
    }

    public ApiResourceEntity getApiResource() {
        return apiResource;
    }

    public void setApiResource(ApiResourceEntity apiResource) {
        this.apiResource = apiResource;
    }
}
