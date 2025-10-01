package com.example.identity_service.repositories.user;


import com.example.identity_service.entities.user.AppUserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUserEntity, String>, JpaSpecificationExecutor<AppUserEntity> {
    Optional<AppUserEntity> findByIdAndDeletedFalse(String id);

    Optional<AppUserEntity> findByUsername(String username);

    @Query(value = """
            SELECT *
            FROM app_user u
            WHERE (:status IS NULL OR u.status = :status)
              AND (
                :q IS NULL
                OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.full_name) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            """,
            countQuery = """
            SELECT COUNT(*)
            FROM app_user u
            WHERE (:status IS NULL OR u.status = :status)
              AND (
                :q IS NULL
                OR LOWER(u.username) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.full_name) LIKE LOWER(CONCAT('%', :q, '%'))
                OR LOWER(u.email) LIKE LOWER(CONCAT('%', :q, '%'))
              )
            """,
            nativeQuery = true)
    Page<AppUserEntity> searchUsers(@Param("q") String q,
                                    @Param("status") Integer status,
                                    Pageable pageable);
}
