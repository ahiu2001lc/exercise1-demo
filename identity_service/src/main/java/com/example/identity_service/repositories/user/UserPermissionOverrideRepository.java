package com.example.identity_service.repositories.user;

import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import com.example.identity_service.entities.user.UserPermissionOverrideId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserPermissionOverrideRepository extends JpaRepository<UserPermissionOverrideEntity, UserPermissionOverrideId> {

    List<UserPermissionOverrideEntity> deleteByIdUserId(String userId);

    List<UserPermissionOverrideEntity> findByUserId(String userId);

}
