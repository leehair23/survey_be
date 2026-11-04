package com.survey.survey_be.services;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class JwtService {
    private static final int DEFAULT_TOKEN_EXPIRATION_MINUTES = 60;
    // private static final int DEFAULT_KEY_SIZE = 2048;
    // private final RsaKeyPairGenerator keyPairGenerator;
    // private final RsaKeyPairRepository rsaKeyPairRepository;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    @Value ("${spring.security.jwt.expiration}")
    private long jwtExpirationMillis;

    @Value("${spring.security.jwt.refresh-token.expiration}")
    private long refreshExpirationMillis;

    public String extractUsername(String token) {
        return extractClaim(token, claims -> (String) claims.get(JwtClaimNames.SUB));
    }

    public Instant extractExpiration(String token) {
        return extractClaim(token, claims -> Instant.ofEpochSecond(((Number) claims.get(JwtClaimNames.EXP)).longValue()));
    }

    public <T> T extractClaim(String token, java.util.function.Function<Map<String, Object>, T> claimsResolver) {
        Jwt jwt = decodeToken(token);
        return claimsResolver.apply(jwt.getClaims());
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpirationMillis);
    }

    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(Map.of(), userDetails, refreshExpirationMillis);
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expirationMillis) {
     // Setup expiresAt time for token
        Instant expiresAt = Instant.now().plus(DEFAULT_TOKEN_EXPIRATION_MINUTES, ChronoUnit.MINUTES);
        
        /**
         * The production ready way to generate RsaKeyPair and token
        */
        // validateTokenExpiration(DEFAULT_TOKEN_EXPIRATION_MINUTES);
        // LocalDateTime keyExpiresAt = LocalDateTime.now(ZoneId.systemDefault()).plusMinutes(DEFAULT_TOKEN_EXPIRATION_MINUTES);
        // KeyPair kp = keyPairGenerator.generateKeyPair(DEFAULT_KEY_SIZE);
        // String publicKeyPem = keyPairGenerator.convertToPemFormat(kp);
        // KeyId keyId = KeyId.generate();
        // RsaKeyPair rsaKeyPair = RsaKeyPair.builder()
        //         .keyId(keyId)
        //         .userId(user.getId())
        //         .publicKey(PublicKey.of(publicKeyPem))
        //         .algorithm("RSA")
        //         .keySize(DEFAULT_KEY_SIZE)
        //         .isActive(true)
        //         .expiresAt(keyExpiresAt)
        //         .build();
        // validateKeyPair(rsaKeyPair);
        // rsaKeyPairRepository.save(rsaKeyPair);
        
        // The simple way
        JwtClaimsSet.Builder claimsBuilder = JwtClaimsSet.builder()
            .issuer("self")
            .issuedAt(Instant.now())
            .expiresAt(expiresAt)
            .subject(userDetails.getUsername());

        // Get extra claims into the ClaimsSet of Jwt Token
        if(extraClaims != null && !extraClaims.isEmpty()) {
            claimsBuilder.claims(c -> c.putAll(extraClaims));
        }

        JwtClaimsSet claims = claimsBuilder.build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        JwtEncoderParameters params = JwtEncoderParameters.from(header, claims);
        Jwt encodedToken = jwtEncoder.encode(params);
        return encodedToken.getTokenValue();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            Jwt jwt = decodeToken(token);
            String username = jwt.getSubject();
            return username != null && username.equals(userDetails.getUsername());
        } catch (JwtException ex) {
            return false;
        }
    }


    private Jwt decodeToken(String token) {
        return jwtDecoder.decode(token);
    }

    /**
     * Validate RSA key pair before creation
     */
    // private void validateKeyPair(RsaKeyPair keyPair) {
    //     keyPair.validate();
    //     // Additional business rules
    //     if (!keyPair.getAlgorithm().equals("RSA")) {
    //         throw new IllegalArgumentException("Only RSA algorithm is supported");
    //     }
    //     if (keyPair.getKeySize() < 2048) {
    //         throw new IllegalArgumentException("Key size must be at least 2048 bits for security");
    //     }
    //     if (keyPair.getKeySize() > 4096) {
    //         throw new IllegalArgumentException("Key size cannot exceed 4096 bits");
    //     }
    // }

    /**
     * Check if key can be used for JWT signing
     */
    // private boolean canUseForSigning(RsaKeyPair keyPair) {
    //     return keyPair.canSign();
    // }

    /**
     * Validate token expiration time
     */
    // private void validateTokenExpiration(int expirationMinutes) {
    //     if (expirationMinutes < 1) {
    //         throw new IllegalArgumentException("Token expiration must be at least 1 minute");
    //     }
    //     if (expirationMinutes > 1440) { // 24 hours
    //         throw new IllegalArgumentException("Token expiration cannot exceed 24 hours (1440 minutes)");
    //     }
    // }
}
