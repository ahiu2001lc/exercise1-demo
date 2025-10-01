package com.example.identity_service.services.api.resource;

import com.example.identity_service.dto.request.api.ApiResourceCreateRequest;
import com.example.identity_service.entities.api.ApiResourceEntity;

public interface ApiResourceService {

    ApiResourceEntity createApiResource(ApiResourceCreateRequest request);


}
