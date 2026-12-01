package com.flowzone.rbac.internal.mapper;

import com.flowzone.rbac.internal.dto.RoleCreationRequest;
import com.flowzone.rbac.internal.dto.RoleResponse;
import com.flowzone.rbac.internal.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleCreationRequest request);

    RoleResponse toRoleResponse(Role role);
}
