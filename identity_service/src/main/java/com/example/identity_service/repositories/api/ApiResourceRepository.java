package com.example.identity_service.repositories.api;

import com.example.identity_service.entities.api.ApiResourceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiResourceRepository extends JpaRepository<ApiResourceEntity, String> {
}
