package com.example.luanvan.service;

import com.example.luanvan.entity.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JWTService {
    private final JwtEncoder jwtEncoder;

    public JWTService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }
    public String createToken(User user) {
        Instant now = Instant.now();
        long exp = 86400L;
        JwtClaimsSet claims=JwtClaimsSet.builder()
                .subject(user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(exp))
                .claim("role",user.getRole())
                .claim("userId",user.getId())
                .build();
        JwtEncoderParameters parameters=JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims);
        return jwtEncoder.encode(parameters).getTokenValue();
    }
}
