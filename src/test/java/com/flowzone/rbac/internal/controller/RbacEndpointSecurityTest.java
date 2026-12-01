package com.flowzone.rbac.internal.controller;

import com.flowzone.rbac.internal.service.PermissionService;
import com.flowzone.rbac.internal.service.RoleService;
import com.flowzone.shared.config.AppConfig;
import com.flowzone.config.CorsConfig;
import com.flowzone.shared.security.CustomJwtDecode;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Quản lý role/permission chỉ dành cho ADMIN: ẩn danh -> 401, USER -> 403, ADMIN -> 200.
 * Dùng cấu hình security thật (AppConfig + CustomJwtDecode) với token HS256 tự ký,
 * không cần Postgres/Redis/RabbitMQ.
 */
@WebMvcTest(controllers = {RoleController.class, PermissionController.class})
@Import({AppConfig.class, CorsConfig.class, CustomJwtDecode.class})
@TestPropertySource(properties = "jwt.signerKey=" + RbacEndpointSecurityTest.SIGNER_KEY)
class RbacEndpointSecurityTest {

    static final String SIGNER_KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    RoleService roleService;

    @MockitoBean
    PermissionService permissionService;

    private static MockHttpServletRequestBuilder createRole() {
        return post("/role").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"MOD\"}");
    }

    private static MockHttpServletRequestBuilder listRoles() {
        return get("/role");
    }

    private static MockHttpServletRequestBuilder createPermission() {
        return post("/permission").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"POST_DELETE\"}");
    }

    @Test
    void anonymous_isRejectedWith401() throws Exception {
        mockMvc.perform(createRole()).andExpect(status().isUnauthorized());
        mockMvc.perform(listRoles()).andExpect(status().isUnauthorized());
        mockMvc.perform(createPermission()).andExpect(status().isUnauthorized());
    }

    @Test
    void user_isRejectedWith403() throws Exception {
        String bearer = bearer("USER");

        mockMvc.perform(createRole().header("Authorization", bearer)).andExpect(status().isForbidden());
        mockMvc.perform(listRoles().header("Authorization", bearer)).andExpect(status().isForbidden());
        mockMvc.perform(createPermission().header("Authorization", bearer)).andExpect(status().isForbidden());
    }

    @Test
    void admin_isAllowed() throws Exception {
        String bearer = bearer("ADMIN");

        mockMvc.perform(createRole().header("Authorization", bearer)).andExpect(status().isOk());
        mockMvc.perform(listRoles().header("Authorization", bearer)).andExpect(status().isOk());
        mockMvc.perform(createPermission().header("Authorization", bearer)).andExpect(status().isOk());
    }

    private static String bearer(String scope) throws Exception {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject("user-1")
                .issueTime(new Date())
                .expirationTime(Date.from(Instant.now().plus(10, ChronoUnit.MINUTES)))
                .claim("scope", scope)
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(SIGNER_KEY.getBytes(StandardCharsets.UTF_8)));
        return "Bearer " + jwt.serialize();
    }
}
