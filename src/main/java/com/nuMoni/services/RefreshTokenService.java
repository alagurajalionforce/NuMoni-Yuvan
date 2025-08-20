package com.nuMoni.services;

import com.nuMoni.dao.RefreshTokenRepository;
import com.nuMoni.dao.UserRepository;
import com.nuMoni.exception.TokenRefreshException;
import com.nuMoni.model.RefreshToken;
import com.nuMoni.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

    @Value("${numoni.app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByRefreshToken(token);
    }

    public RefreshToken createRefreshToken(String userId) {
    	System.out.println("userId==="+userId);

        RefreshToken refreshToken = new RefreshToken();
        Optional<User> user = userRepository.findById(userId);
        refreshToken.setUserId(user.get().getId());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        refreshToken.setRefreshToken(UUID.randomUUID().toString());
        refreshToken = refreshTokenRepository.save(refreshToken);
        return refreshToken;
    }

    public RefreshToken verifyExpiration(RefreshToken token) {

        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            // Log the expiration details
            logger.warn("Refresh token expired: {}. Expiry date: {}", token.getRefreshToken(), token.getExpiryDate());

            try {
                // Attempt to delete the expired token
                refreshTokenRepository.delete(token);
                logger.info("Expired refresh token deleted successfully: {}", token.getRefreshToken());
            } catch (Exception e) {
                // Log if deletion fails
                logger.error("Failed to delete expired refresh token: {}. Error: {}", token.getRefreshToken(), e.getMessage(), e);
            }

            // Throw exception for expired token
            throw new TokenRefreshException(token.getRefreshToken(),
                    String.format("Refresh token expired at %s. Please make a new signin request.", token.getExpiryDate()));
        }
        return token;
    }

    public void delete(String userId) {
        List<RefreshToken> refreshToken = refreshTokenRepository.findByUserId(userId);
        refreshTokenRepository.deleteAll(refreshToken);
    }


}
