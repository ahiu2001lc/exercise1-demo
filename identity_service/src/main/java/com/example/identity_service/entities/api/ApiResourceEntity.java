package com.example.identity_service.entities.api;

import com.example.identity_service.entities.permission.PermissionEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.GenericGenerator;
import java.util.Set;
import java.util.HashSet;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(
        name = "api_resource",
        indexes = {
                @Index(name = "idx_api_resource_path_method", columnList = "path_pattern, method", unique = true)
        }
)
public class ApiResourceEntity {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", columnDefinition = "BINARY(16)")
    private String id;

    @Column(name = "resource", length = 128, nullable = false)
    private String resource;

    @Column(name = "path_pattern", length = 255, nullable = false)
    private String pathPattern;

    @Column(name = "method", length = 16, nullable = false)
    private String method;

    @Column(name = "description", length = 255)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToMany(mappedBy = "apiResources")
    private Set<PermissionEntity> permissions = new HashSet<>();
}