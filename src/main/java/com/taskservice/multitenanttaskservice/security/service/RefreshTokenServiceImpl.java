package com.taskservice.multitenanttaskservice.security.service;

import com.taskservice.multitenanttaskservice.entity.Users.User;
import com.taskservice.multitenanttaskservice.exception.InvalidRefreshTokenException;
import com.taskservice.multitenanttaskservice.security.entity.RefreshToken;
import com.taskservice.multitenanttaskservice.security.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    
    private final SecureRandom  secureRandom = new SecureRandom();
    
    private String generateRefreshToken() {
        
        byte[] randomBytes = new byte[64];
        
        secureRandom.nextBytes(randomBytes);
        
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
    
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );
            
            return HexFormat.of().formatHex(hash);
            
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", e
            );
        }
    }
    @Override
    @Transactional
    public String createRefreshToken(User user) {
        
        // 1. Generate the raw token sent to the client
        String rawToken = generateRefreshToken();
        
        // 2. Hash it before storing
        String tokenHash = hashToken(rawToken);
        
        // 3. Find the existing token for this user, or create one
        RefreshToken refreshToken = refreshTokenRepository
                .findByUser(user)
                .orElseGet(RefreshToken::new);
        
        // 4. Set the new token details
        refreshToken.setToken(tokenHash);
        refreshToken.setUser(user);
        refreshToken.setUpdatedAt(LocalDateTime.now());
        refreshToken.setExpiryDate(LocalDateTime.now().plusDays(30));
        
        // 5. Persist it
        refreshTokenRepository.save(refreshToken);
        
        // 6. Return the raw token, never the hash
        return rawToken;
    }
    
    @Override
    public RefreshToken findUserByRefreshToken(String refreshToken) {
        String hashToken = hashToken(refreshToken);
        
        return refreshTokenRepository.findByToken(hashToken)
                .orElseThrow(() -> new InvalidRefreshTokenException("invalid refresh token"));
    }
}
