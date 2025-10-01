package com.example.identity_service.services.auth.UserAuth;

import com.example.identity_service.entities.permission.PermissionEntity;
import com.example.identity_service.entities.user.AppUserEntity;
import com.example.identity_service.entities.user.UserPermissionOverrideEntity;
import com.example.identity_service.repositories.user.AppUserRepository;
import com.example.identity_service.repositories.user.UserPermissionOverrideRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserDetailsAuthServiceImp implements UserDetailsService {

    private final AppUserRepository appUserRepository;

    private final UserPermissionOverrideRepository overrideRepository;

    public UserDetailsAuthServiceImp(AppUserRepository appUserRepository, UserPermissionOverrideRepository overrideRepository) {
        this.appUserRepository = appUserRepository;
        this.overrideRepository = overrideRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUserEntity user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // Lấy tất cả permission từ roles
        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getCode)
                .collect(Collectors.toSet());

        // Lấy override từ user_permission_override
        List<UserPermissionOverrideEntity> overrides = overrideRepository.findByUserId(user.getId());

        for (UserPermissionOverrideEntity o : overrides) {
            String code = o.getPermission().getCode();
            if (UserPermissionOverrideEntity.Effect.DENY.equals(o.getEffect())) {
                permissions.remove(code); // nếu bị DENY thì ko được cấp quyền
            } else {
                permissions.add(code);
            }
        }

        // Chuyển sang GrantedAuthority
        Set<GrantedAuthority> authorities = permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());

        // Debug
        authorities.forEach(a -> System.out.println("Permission: " + a.getAuthority()));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}
