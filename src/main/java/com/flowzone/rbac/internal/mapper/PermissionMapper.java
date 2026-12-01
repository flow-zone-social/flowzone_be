package com.flowzone.rbac.internal.mapper;

import com.flowzone.rbac.internal.dto.PermissionRequest;
import com.flowzone.rbac.internal.dto.PermissionResponse;
import com.flowzone.rbac.internal.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request);
    PermissionResponse toPermissionResponse(Permission permission);
}
