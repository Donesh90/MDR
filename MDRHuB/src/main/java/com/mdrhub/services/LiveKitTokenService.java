package com.mdrhub.services;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class LiveKitTokenService {
    @Value("${livekit.api-key:}")
    private String apiKey;
    @Value("${livekit.api-secret:}")
    private String apiSecret;

    public String createJoinToken(String identity, String roomName, boolean canPublish) {
        if (apiKey == null || apiKey.isBlank() || apiSecret == null || apiSecret.length() < 32) {
            throw new IllegalStateException("LiveKit API credentials are not configured.");
        }
        SecretKey key = Keys.hmacShaKeyFor(apiSecret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiry = new Date(now.getTime() + 60L * 60L * 1000L);

        Map<String, Object> videoGrant = Map.of(
                "roomJoin", true,
                "room", roomName,
                "canPublish", canPublish,
                "canSubscribe", true,
                "canPublishData", true
        );

        return Jwts.builder()
                .issuer(apiKey)
                .subject(identity)
                .issuedAt(now)
                .expiration(expiry)
                .claim("video", videoGrant)
                .signWith(key)
                .compact();
    }
}
