package com.flowzone.rbac.api;

import com.flowzone.rbac.internal.entity.Role;

public interface RoleApi {

    /** Lấy role theo tên, ném ROLE_NOT_FOUND nếu không tồn tại. */
    Role findByName(String name);
}
