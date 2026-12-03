package com.taskservice.multitenanttaskservice.security.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Component
@SuppressWarnings({"unchecked"})
public class JwtUtils {
    @Value("${jwt.key}")
    private String jwtKey;
    
    
    public String generateToken(String email, Collection<? extends GrantedAuthority> role,
            String userId, String userType, Long tenantId) {
        return Jwts.builder()
                .subject(userId)
                .claim("email",email)
                .claim("userType",userType)
                .claim("tenantId",tenantId)
                .claim("role",
                        role.stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList())
                .signWith(getSignKey())
                .expiration(new Date(System.currentTimeMillis() + 15 * 60 * 1000))                .issuedAt(new Date())
                .compact();
        
    }
    public String getEmail(String token) {
        return validateAndExtractClaims(token).get("email",String.class);
    }
    
    private SecretKey getSignKey() {
        byte[] encodedKey = Decoders.BASE64.decode(jwtKey);
        return Keys.hmacShaKeyFor(encodedKey);
    }
    
    
    public List<String> getRoles(String token) {
        return (List<String>) validateAndExtractClaims(token)
                .get("role", List.class);
    }
    
    public  Claims validateAndExtractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
    
    public String getUserId(String token) {
        return validateAndExtractClaims(token).getSubject();
    }
    
    
}
