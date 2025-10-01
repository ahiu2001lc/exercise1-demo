package com.example.identity_service.services.api.resource;

import com.example.identity_service.dto.request.api.ApiResourceCreateRequest;
import com.example.identity_service.entities.api.ApiResourceEntity;
import com.example.identity_service.repositories.api.ApiResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class ApiResourceServiceImp implements ApiResourceService{
    @Autowired
    private ApiResourceRepository apiResourceRepository;

    // tạo mới Api Resource
    public ApiResourceEntity createApiResource(ApiResourceCreateRequest request){
        ApiResourceEntity api = new ApiResourceEntity();

        api.setResource(request.getResource());
        api.setPathPattern(request.getPathPattern());
        api.setMethod(request.getMethod());
        api.setDescription(request.getDescription());

        return apiResourceRepository.save(api);
    }

}
