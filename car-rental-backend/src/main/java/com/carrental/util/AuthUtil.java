package com.carrental.util;

import com.carrental.config.JwtUtil;
import com.carrental.entity.User;
import com.carrental.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Utility class for consistent JWT authentication and authorization
 */
@Component
@RequiredArgsConstructor
public class AuthUtil {
    
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    
    /**
     * Extract authenticated user from Authorization header
     * @param authHeader Authorization header value (e.g., "Bearer token")
     * @return Optional containing User if authenticated, empty if not
     */
    public Optional<User> getAuthenticatedUser(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return Optional.empty();
        }
        
        try {
            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);
            
            if (userId == null) {
                return Optional.empty();
            }
            
            return userRepository.findById(userId);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    
    /**
     * Extract user role from Authorization header
     * @param authHeader Authorization header value
     * @return User role if authenticated, null otherwise
     */
    public User.Role getUserRole(String authHeader) {
        Optional<User> userOpt = getAuthenticatedUser(authHeader);
        return userOpt.map(User::getRole).orElse(null);
    }
    
    /**
     * Extract user ID from Authorization header
     * @param authHeader Authorization header value
     * @return User ID if authenticated, null otherwise
     */
    public Long getUserId(String authHeader) {
        Optional<User> userOpt = getAuthenticatedUser(authHeader);
        return userOpt.map(User::getId).orElse(null);
    }
}
