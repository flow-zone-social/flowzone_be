package com.flowzone.auth.internal.service;

import com.flowzone.user.internal.entity.User;
import com.flowzone.shared.exception.StatusCode;
import com.flowzone.shared.exception.AppException;
import com.flowzone.user.internal.repository.UserRepository;
import com.flowzone.auth.internal.service.JwtService;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class JwtServiceImpl implements JwtService {

    UserRepository userRepository;

    @NonFinal
    @Value("${jwt.signerKey}")
    String signerKey;

    @NonFinal
    @Value("${jwt.duration}")
    long durationTime;

    @Override
    public String generateToken(String accountId) {
        // role là LAZY và open-in-view=false: phải fetch cùng user, nếu không getRole().getName()
        // sẽ ném LazyInitializationException khi caller không có @Transactional (vd login()).
        User account = userRepository.findWithRoleById(accountId)
                .orElseThrow(() -> new AppException(StatusCode.USER_NOT_FOUND));

        JWTClaimsSet claimsSet = buildClaimsSet(account);
        return signToken(claimsSet);
    }

    @Override
    public boolean verifyToken(String token) {
        try {
            JWSVerifier verifier = new MACVerifier(getSignerKey());
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.verify(verifier) && !isTokenExpired(signedJWT);
        } catch (JOSEException | ParseException e) {
            log.error("Có lỗi trong quá trình phân tích Token.");
            throw new AppException(StatusCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    @Override
    public byte[] getSignerKey() {
        if (signerKey == null || signerKey.isEmpty()) throw new AppException(StatusCode.UNCATEGORIZED_EXCEPTION);
        return signerKey.getBytes();
    }

    @Override
    public String getUserId(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            return signedJWT.getJWTClaimsSet().getSubject();
        } catch (ParseException e) {
            log.error("Không thể lấy userId từ token: {}", e.getMessage());
            throw new AppException(StatusCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    @Override
    public String getToken(String authorization) {
        if(authorization == null || !authorization.startsWith("Bearer ")){
            throw new AppException(StatusCode.UNAUTHENTICATED);
        }
        return authorization.substring(7);
    }

    private JWTClaimsSet buildClaimsSet(User account) {
        String scope = account.getRole() != null ? account.getRole().getName() : "";
        log.info("[JWT-DEBUG] accountId={}, username={}, roleObj={}, roleName={}, scopeClaim='{}'",
                account.getId(),
                account.getUsername(),
                account.getRole(),
                account.getRole() != null ? account.getRole().getName() : "NULL",
                scope);
        return new JWTClaimsSet.Builder()
                .subject(account.getId())
                .issueTime(new Date())
                .expirationTime(new Date(Instant.now().plus(durationTime, ChronoUnit.MINUTES).toEpochMilli()))
                .claim("scope", scope)
                .build();
    }

    private String signToken(JWTClaimsSet claimsSet) {
        try {
            JWSObject jwsObject = new JWSObject(
                    new JWSHeader(JWSAlgorithm.HS256),
                    new Payload(claimsSet.toJSONObject())
            );
            byte[] key = getSignerKey();
            if (key.length < 32) throw new AppException(StatusCode.WEAK_SECRET_KEY);
            jwsObject.sign(new MACSigner(key));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Không tạo được token: {}", e.getMessage(), e);
            throw new AppException(StatusCode.UNCATEGORIZED_EXCEPTION);
        }
    }

    private boolean isTokenExpired(SignedJWT signedJWT) throws ParseException {
        return signedJWT.getJWTClaimsSet().getExpirationTime().toInstant().isBefore(Instant.now());
    }
}
