package com.ecommerce.backend.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String HEADER_JSON = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";

    private final ObjectMapper objectMapper;
    private final byte[] secretKey;
    private final long expirationMs;

    public JwtService(ObjectMapper objectMapper,
                      @Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.objectMapper = objectMapper;
        this.secretKey = secret.getBytes(StandardCharsets.UTF_8);
        this.expirationMs = expirationMs;
    }

    public String generateToken(String username, String role) {
        long now = Instant.now().toEpochMilli();
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("sub", username);
        claims.put("role", role);
        claims.put("iat", now / 1000L);
        claims.put("exp", (now + expirationMs) / 1000L);

        try {
            String header = base64Url(HEADER_JSON.getBytes(StandardCharsets.UTF_8));
            String payload = base64Url(objectMapper.writeValueAsBytes(claims));
            String signature = sign(header + "." + payload);
            return header + "." + payload + "." + signature;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate token", ex);
        }
    }

    public boolean isTokenValid(String token) {
        try {
            Map<String, Object> claims = getClaims(token);
            Object expValue = claims.get("exp");
            if (expValue == null) {
                return false;
            }
            long exp = Long.parseLong(expValue.toString());
            return Instant.now().getEpochSecond() < exp;
        } catch (Exception ex) {
            return false;
        }
    }

    public String extractUsername(String token) {
        return getClaims(token).getOrDefault("sub", "").toString();
    }

    public String extractRole(String token) {
        return getClaims(token).getOrDefault("role", "USER").toString();
    }

    private Map<String, Object> getClaims(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new IllegalArgumentException("Invalid token");
            }
            String expectedSignature = sign(parts[0] + "." + parts[1]);
            if (!MessageDigestIsEqual.safeEquals(expectedSignature, parts[2])) {
                throw new IllegalArgumentException("Invalid signature");
            }
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            return objectMapper.readValue(decoded, new TypeReference<Map<String, Object>>() {});
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid token", ex);
        }
    }

    // Public helper to access token claims for diagnostics
    public Map<String, Object> parseClaims(String token) {
        return getClaims(token);
    }

    private String sign(String data) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(secretKey, HMAC_ALGORITHM));
        return base64Url(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    private String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static final class MessageDigestIsEqual {
        private static boolean safeEquals(String first, String second) {
            if (first == null || second == null) {
                return false;
            }
            return java.security.MessageDigest.isEqual(
                    first.getBytes(StandardCharsets.UTF_8),
                    second.getBytes(StandardCharsets.UTF_8));
        }
    }
}
