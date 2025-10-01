package com.example.identity_service.repositories.permission;

import com.example.identity_service.entities.permission.PermissionApiResourceEntity;
import com.example.identity_service.entities.permission.PermissionApiResourceId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PermissionApiResourceRepository extends JpaRepository<PermissionApiResourceEntity, PermissionApiResourceId> {
    void deleteByPermissionId(String permissionId);
}
