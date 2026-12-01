package com.flowzone.rbac.internal.service;

import com.flowzone.rbac.api.RoleApi;
import com.flowzone.rbac.internal.dto.RoleCreationRequest;
import com.flowzone.rbac.internal.dto.RoleResponse;
import com.flowzone.rbac.internal.entity.Permission;
import com.flowzone.rbac.internal.entity.Role;
import com.flowzone.shared.exception.StatusCode;
import com.flowzone.shared.exception.AppException;
import com.flowzone.rbac.internal.mapper.RoleMapper;
import com.flowzone.rbac.internal.repository.PermissionRepository;
import com.flowzone.rbac.internal.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleServiceImpl implements RoleService, RoleApi {

    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    @Override
    public RoleResponse createRole(RoleCreationRequest request) {
        Role role = roleMapper.toRole(request);
        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));
        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(roleMapper::toRoleResponse)
                .toList();
    }

    @Override
    public RoleResponse updateRole(String roleId, Set<String> newPermissions) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new AppException(StatusCode.ROLE_NOT_FOUND));

        var permissions = permissionRepository.findAllById(newPermissions);
        Set<Permission> permissionSet = role.getPermissions() != null ? role.getPermissions() : new HashSet<>();
        permissionSet.addAll(permissions);
        role.setPermissions(permissionSet);

        return roleMapper.toRoleResponse(roleRepository.save(role));
    }

    @Override
    public void deleteRole(String name) {
        roleRepository.deleteById(name);
    }

    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new AppException(StatusCode.ROLE_NOT_FOUND));
    }
}
