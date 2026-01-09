package org.smartsprout.smartsprout_backend_v2.controller;

import org.smartsprout.smartsprout_backend_v2.dto.*;
import org.smartsprout.smartsprout_backend_v2.services.DeviceService;
import org.smartsprout.smartsprout_backend_v2.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
public class RegisterController {
    
    private final UserService userService;
    private final DeviceService deviceService;
    
    @Autowired
    public RegisterController(UserService userService, DeviceService deviceService) {
        this.userService = userService;
        this.deviceService = deviceService;
    }
    
    @PostMapping("/register-user")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUserRequest request) {
        try {
            UserInfo userInfo = userService.registerUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(userInfo);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/register-device")
    public ResponseEntity<?> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        try {
            DeviceInfo device = deviceService.registerDevice(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(device);
        } catch (RuntimeException e) {
            int statusCode = e.getMessage().contains("đã tồn tại") ? HttpStatus.BAD_REQUEST.value() : HttpStatus.UNAUTHORIZED.value();
            return ResponseEntity.status(statusCode).body(Map.of("error", e.getMessage()));
        }
    }
}

