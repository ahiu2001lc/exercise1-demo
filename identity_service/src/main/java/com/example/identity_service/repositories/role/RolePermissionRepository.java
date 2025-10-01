package com.example.identity_service.repositories.role;

import com.example.identity_service.entities.role.RolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, String> {

    boolean existsByPermissionIdAndRoleIdIn(String permissionId, List<String> roleIds);

    @Query("select p.code from RolePermissionEntity rp " +
            "join rp.permission p " +
            "where rp.role.id in :roleIds")
    List<String> findCodesByRoleIds(@Param("roleIds") List<String> roleIds);
}
