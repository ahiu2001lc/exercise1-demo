package com.example.identity_service.repositories.user;

import com.example.identity_service.entities.user.UserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, String> {

    @Query("SELECT DISTINCT ur.role.id " +
            "FROM UserRoleEntity ur " +
            "WHERE ur.role.deleted = false")
    List<String> findAllRoleIdsAssignedToAnyUser();

    @Query("select ur.role.id from UserRoleEntity ur where ur.user.id = :userId")
    List<String> findAllRoleIdsByUserId(@Param("userId") String userId);

}
