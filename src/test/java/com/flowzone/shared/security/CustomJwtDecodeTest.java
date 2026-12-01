package com.flowzone.shared.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Token do JwtServiceImpl phát hành: HS256, key = bytes của chuỗi jwt.signerKey.
 * Decoder phải tự verify chữ ký + hạn dùng, vì Spring Security tin hoàn toàn vào kết quả của JwtDecoder.
 */
class CustomJwtDecodeTest {

    private static final String SIGNER_KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String OTHER_KEY = "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210";

    private final CustomJwtDecode decoder = new CustomJwtDecode(SIGNER_KEY);

    @Test
    void validToken_isDecoded() throws Exception {
        String token = sign(SIGNER_KEY, claims("user-1", "ADMIN", Instant.now().plus(10, ChronoUnit.MINUTES)));

        Jwt jwt = decoder.decode(token);

        assertThat(jwt.getSubject()).isEqualTo("user-1");
        assertThat(jwt.getClaimAsString("scope")).isEqualTo("ADMIN");
    }

    @Test
    void tokenSignedWithAnotherKey_isRejected() throws Exception {
        String forged = sign(OTHER_KEY, claims("attacker", "ADMIN", Instant.now().plus(10, ChronoUnit.MINUTES)));

        assertThatThrownBy(() -> decoder.decode(forged)).isInstanceOf(JwtException.class);
    }

    @Test
    void unsignedToken_isRejected() {
        String unsigned = new PlainJWT(claims("attacker", "ADMIN", Instant.now().plus(10, ChronoUnit.MINUTES))).serialize();

        assertThatThrownBy(() -> decoder.decode(unsigned)).isInstanceOf(JwtException.class);
    }

    @Test
    void expiredToken_isRejected() throws Exception {
        String expired = sign(SIGNER_KEY, claims("user-1", "USER", Instant.now().minus(2, ChronoUnit.HOURS)));

        assertThatThrownBy(() -> decoder.decode(expired)).isInstanceOf(JwtException.class);
    }

    @Test
    void tokenWithoutExpiration_isRejected() throws Exception {
        String noExp = sign(SIGNER_KEY, new JWTClaimsSet.Builder()
                .subject("user-1").issueTime(new Date()).claim("scope", "USER").build());

        assertThatThrownBy(() -> decoder.decode(noExp)).isInstanceOf(JwtException.class);
    }

    private static JWTClaimsSet claims(String subject, String scope, Instant expiresAt) {
        return new JWTClaimsSet.Builder()
                .subject(subject)
                .issueTime(Date.from(expiresAt.minus(1, ChronoUnit.HOURS)))
                .expirationTime(Date.from(expiresAt))
                .claim("scope", scope)
                .build();
    }

    private static String sign(String key, JWTClaimsSet claims) throws Exception {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(key.getBytes(StandardCharsets.UTF_8)));
        return jwt.serialize();
    }
}
