package org.smartsprout.smartsprout_backend_v2.controller;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.services.TokenService;
import org.smartsprout.smartsprout_backend_v2.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Validated
public class LoginController {
    
    private final UserService userService;
    private final TokenService tokenService;
    
    @Autowired
    public LoginController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request)
            .map(loginData -> ResponseEntity.ok(loginData))
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Email hoặc mật khẩu không hợp lệ")));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            HttpServletResponse response) {
        return Optional.ofNullable(authHeader)
            .filter(header -> header.startsWith("Bearer "))
            .map(header -> header.substring(7))
            .map(token -> {
                tokenService.deleteToken(token);
                
                // Clear cookies by setting them with Max-Age=0
                Cookie cookie = new Cookie("token", "");
                cookie.setMaxAge(0);
                cookie.setPath("/");
                cookie.setHttpOnly(true);
                cookie.setSecure(true);
                response.addCookie(cookie);
                
                return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công"));
            })
            .orElse(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Không có token được cung cấp")));
    }
}

