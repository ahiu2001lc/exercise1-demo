package com.example.identity_service.services.permission;

import com.example.identity_service.dto.response.api.PermissionApiResourceResponse;
import com.example.identity_service.dto.response.permission.PermissionResponse;
import com.example.identity_service.dto.request.permission.PermissionCreateRequest;
import com.example.identity_service.dto.request.permission.PermissionUpdateRequest;
import com.example.identity_service.entities.api.ApiResourceEntity;
import com.example.identity_service.entities.permission.PermissionApiResourceEntity;
import com.example.identity_service.entities.permission.PermissionApiResourceId;
import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.exception.ResourceNotFoundException;
import com.example.identity_service.repositories.api.ApiResourceRepository;
import com.example.identity_service.repositories.permission.PermissionApiResourceRepository;
import com.example.identity_service.repositories.permission.PermissionRepository;
import com.example.identity_service.repositories.role.RolePermissionRepository;
import com.example.identity_service.repositories.role.RoleRepository;
import com.example.identity_service.repositories.user.UserRoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class PermissionServiceImp implements PermissionService{
    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private ApiResourceRepository apiResourceRepository;

    @Autowired
    private PermissionApiResourceRepository permissionApiResourceRepository;

    // tạo mới Permission
    public PermissionEntity createPermission(PermissionCreateRequest request){
        PermissionEntity per = new PermissionEntity();

        per.setCode(request.getCode());
        per.setName(request.getName());
        per.setResource(request.getResource());
        per.setAction(request.getAction());
        per.setDescription(request.getDescription());

        return permissionRepository.save(per);
    }

    // Tìm Permission theo id, ném exception nếu không tìm thấy
    public PermissionEntity getPermissionById(String id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found"));
    }

    //  trả DTO
    public PermissionResponse getPermissionResponseById(String id) {
        PermissionEntity per = getPermissionById(id);
        return new PermissionResponse(per); // dùng constructor DTO
    }

    // Tìm tất cả role
    public Page<PermissionResponse> getAllPermissions(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PermissionEntity> permissions = permissionRepository.findAll(pageable);
        return permissions.map(PermissionResponse::new); // map entity -> DTO
    }

    // cập nhật permission
    public PermissionResponse updatePermission(String id, PermissionUpdateRequest request) {
        PermissionEntity per = getPermissionById(id);

        // kiểm tra version client gửi có khớp không
        if (!per.getVersion().equals(request.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(PermissionEntity.class, id);
        }
        per.setCode(request.getCode());
        per.setName(request.getName());
        per.setResource(request.getResource());
        per.setAction(request.getAction());
        per.setDescription(request.getDescription());

        PermissionEntity savedPer = permissionRepository.save(per);

        return new PermissionResponse(savedPer); // dùng constructor
    }

    // xóa mềm
    public void softDeletePermission(String id){
        // lấy permission chưa bị soft-delete
        PermissionEntity per = permissionRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Permission not found or already deleted"));

        // Lấy tất cả role đang gán cho user
        List<String> roleIds = userRoleRepository.findAllRoleIdsAssignedToAnyUser();

        // Kiểm tra xem permission có gán cho bất kỳ role nào trong danh sách này không
        boolean isAssigned = rolePermissionRepository.existsByPermissionIdAndRoleIdIn(id, roleIds);

        if (isAssigned) {
            throw new RuntimeException("Cannot delete permission; it is still assigned to users via roles");
        }

        // soft-delete sau khi check mapping
        per.setDeleted(true);
        permissionRepository.save(per);
    }

    // gán route từ api cho permission trong filter
    @Transactional
    public PermissionApiResourceResponse assignResources(String permissionId, List<String> resourceIds) {
        PermissionEntity permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        // Xóa toàn bộ mapping cũ
        permissionApiResourceRepository.deleteByPermissionId(permissionId);

        // Tạo mới mapping
        List<PermissionApiResourceEntity> entities = resourceIds.stream()
                .map(rid -> {
                    ApiResourceEntity resource = apiResourceRepository.findById(rid)
                            .orElseThrow(() -> new RuntimeException("Resource not found: " + rid));

                    PermissionApiResourceEntity mapping = new PermissionApiResourceEntity();
                    mapping.setId(new PermissionApiResourceId(permissionId, rid));
                    mapping.setPermission(permission);
                    mapping.setApiResource(resource);
                    return mapping;
                }).toList();

        permissionApiResourceRepository.saveAll(entities);

        return new PermissionApiResourceResponse(
                permissionId,
                resourceIds
        );
    }
}
