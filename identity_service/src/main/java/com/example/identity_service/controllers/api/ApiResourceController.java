package com.example.identity_service.controllers.api;

import com.example.identity_service.dto.response.api.ApiResourceResponse;
import com.example.identity_service.dto.request.api.ApiResourceCreateRequest;
import com.example.identity_service.entities.api.ApiResourceEntity;
import com.example.identity_service.services.api.resource.ApiResourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resources")
public class ApiResourceController {
    @Autowired
    private ApiResourceService apiResourceService;

    @PostMapping
    public ResponseEntity<ApiResourceResponse> createApiResource(@RequestBody ApiResourceCreateRequest request) {
        ApiResourceEntity api = apiResourceService.createApiResource(request);
        ApiResourceResponse response = new ApiResourceResponse(api);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
