package org.smartsprout.smartsprout_backend_v2.services;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.entity.User;
import org.smartsprout.smartsprout_backend_v2.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenService tokenService;
    
    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                      JwtService jwtService, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenService = tokenService;
    }
    
    public UserInfo registerUser(RegisterUserRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email đã tồn tại");
        }
        
        // Create new user
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        // Hash password before saving
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Save user to database
        User savedUser = userRepository.save(user);
        
        return new UserInfo(
            savedUser.getUserId(),
            savedUser.getFirstName(),
            savedUser.getLastName(),
            savedUser.getEmail()
        );
    }
    
    public Optional<Map<String, Object>> login(LoginRequest request) {
        return userRepository.findByEmail(request.getEmail())
            .filter(user -> passwordEncoder.matches(request.getPassword(), user.getPassword()))
            .map(user -> {
                // Generate JWT token
                String token = jwtService.generateToken(user.getUserId(), user.getEmail());
                
                // Save token to Redis with TTL
                tokenService.saveToken(token, user.getUserId().toString());
                
                // Build UserInfo
                UserInfo userInfo = new UserInfo(
                    user.getUserId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail()
                );
                
                // Build result map with token and userInfo
                Map<String, Object> result = new HashMap<>();
                result.put("token", token);
                result.put("userInfo", userInfo);
                
                return result;
            });
    }
}

