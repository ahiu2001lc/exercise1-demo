package com.example.identity_service.repositories.permission;

import com.example.identity_service.entities.permission.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, String>, JpaSpecificationExecutor<PermissionEntity> {
    Optional<PermissionEntity> findByIdAndDeletedFalse(String id);
}
