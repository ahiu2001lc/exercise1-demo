package com.example.identity_service;

import com.example.identity_service.dto.response.permission.PermissionCheckResponse;
import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import com.example.identity_service.repositories.role.RolePermissionRepository;
import com.example.identity_service.repositories.user.UserPermissionOverrideRepository;
import com.example.identity_service.repositories.user.UserRoleRepository;
import com.example.identity_service.services.auth.PermissionAuth.PermissionAuthServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class AuthorizationServiceTest {
    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private RolePermissionRepository rolePermissionRepository;

    @Mock
    private UserPermissionOverrideRepository userPermissionOverrideRepository;

    @InjectMocks
    private PermissionAuthServiceImp authorizationService;

    private static final String USER_ID = "u1";
    private static final String PERM_CODE = "READ_DATA";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // clear cache trước mỗi test
        authorizationService.invalidateCache(USER_ID);
    }

    @Test
    void testGrantedByRole() {
        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(List.of("r1"));
        when(rolePermissionRepository.findCodesByRoleIds(List.of("r1")))
                .thenReturn(List.of(PERM_CODE));
        when(userPermissionOverrideRepository.findByUserId(USER_ID)).thenReturn(Collections.emptyList());

        PermissionCheckResponse response = authorizationService.checkPermission(USER_ID, PERM_CODE);

        assertTrue(response.isGranted());
        assertEquals("Granted by role", response.getReason());
    }

    @Test
    void testDeniedByOverride() {
        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(List.of("r1"));
        when(rolePermissionRepository.findCodesByRoleIds(List.of("r1")))
                .thenReturn(List.of(PERM_CODE));

        PermissionEntity permEntity = new PermissionEntity();
        permEntity.setCode(PERM_CODE);

        UserPermissionOverrideEntity deny = new UserPermissionOverrideEntity();
        deny.setPermission(permEntity);
        deny.setEffect(UserPermissionOverrideEntity.Effect.DENY);

        when(userPermissionOverrideRepository.findByUserId(USER_ID))
                .thenReturn(List.of(deny));

        PermissionCheckResponse response = authorizationService.checkPermission(USER_ID, PERM_CODE);

        assertFalse(response.isGranted());
        assertEquals("Denied by user override", response.getReason());
    }

    @Test
    void testGrantedByOverrideAllow() {
        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(Collections.emptyList());
        when(rolePermissionRepository.findCodesByRoleIds(Collections.emptyList()))
                .thenReturn(Collections.emptyList());

        PermissionEntity permEntity = new PermissionEntity();
        permEntity.setCode(PERM_CODE);

        UserPermissionOverrideEntity allow = new UserPermissionOverrideEntity();
        allow.setPermission(permEntity);
        allow.setEffect(UserPermissionOverrideEntity.Effect.ALLOW);

        when(userPermissionOverrideRepository.findByUserId(USER_ID))
                .thenReturn(List.of(allow));

        PermissionCheckResponse response = authorizationService.checkPermission(USER_ID, PERM_CODE);

        assertTrue(response.isGranted());
        assertEquals("Granted by user override", response.getReason());
    }

    @Test
    void testNotGrantedWhenNoRoleAndNoOverride() {
        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(Collections.emptyList());
        when(rolePermissionRepository.findCodesByRoleIds(Collections.emptyList()))
                .thenReturn(Collections.emptyList());
        when(userPermissionOverrideRepository.findByUserId(USER_ID))
                .thenReturn(Collections.emptyList());

        PermissionCheckResponse response = authorizationService.checkPermission(USER_ID, PERM_CODE);

        assertFalse(response.isGranted());
        assertEquals("Not granted", response.getReason());
    }

    @Test
    void testCacheInvalidation() {
        // Lần đầu -> granted qua role
        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(List.of("r1"));
        when(rolePermissionRepository.findCodesByRoleIds(List.of("r1")))
                .thenReturn(List.of(PERM_CODE));
        when(userPermissionOverrideRepository.findByUserId(USER_ID)).thenReturn(Collections.emptyList());

        PermissionCheckResponse response1 = authorizationService.checkPermission(USER_ID, PERM_CODE);
        assertTrue(response1.isGranted());

        // Clear cache và đổi dữ liệu -> không granted nữa
        authorizationService.invalidateCache(USER_ID);

        when(userRoleRepository.findAllRoleIdsByUserId(USER_ID)).thenReturn(Collections.emptyList());
        when(rolePermissionRepository.findCodesByRoleIds(Collections.emptyList()))
                .thenReturn(Collections.emptyList());

        PermissionCheckResponse response2 = authorizationService.checkPermission(USER_ID, PERM_CODE);
        assertFalse(response2.isGranted());
    }
}
