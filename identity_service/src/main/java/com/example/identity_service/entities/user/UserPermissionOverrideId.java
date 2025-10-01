package com.example.identity_service.entities.user;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode
@Embeddable
public class UserPermissionOverrideId implements Serializable {

    @Column(name = "user_id", columnDefinition = "UUID")
    private String userId;

    @Column(name = "permission_id", columnDefinition = "UUID")
    private String permissionId;

    public UserPermissionOverrideId(String userId, String permissionId) {
        this.userId = userId;
        this.permissionId = permissionId;
    }
}
