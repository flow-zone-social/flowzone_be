package com.flowzone.rbac.internal.service;

import com.flowzone.rbac.internal.dto.RoleCreationRequest;
import com.flowzone.rbac.internal.dto.RoleResponse;

import java.util.List;
import java.util.Set;

public interface RoleService {
    RoleResponse createRole(RoleCreationRequest request);
    List<RoleResponse> getAllRoles();
    RoleResponse updateRole(String roleId, Set<String> newPermissions);
    void deleteRole(String name);
}
