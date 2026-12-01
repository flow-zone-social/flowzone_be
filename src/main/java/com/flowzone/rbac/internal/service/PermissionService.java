package com.flowzone.rbac.internal.service;

import com.flowzone.rbac.internal.dto.PermissionRequest;
import com.flowzone.rbac.internal.dto.PermissionResponse;

import java.util.List;

public interface PermissionService {
    PermissionResponse createPermission(PermissionRequest request);
    List<PermissionResponse> getAllPermissions();
    void deletePermission(String name);
}
