package com.klu.controller;

import com.klu.model.User;
import com.klu.service.UserService;
import com.klu.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService; // ✅ use service (encodes password before saving)

    // ✅ Register endpoint
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        User savedUser = userService.registerUser(user);
        System.out.println("✅ User registered: " + savedUser.getEmail());
        return ResponseEntity.ok(savedUser);
    }

    // ✅ Login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        try {
            System.out.println("🔎 Attempting login for: " + loginRequest.getEmail());

            // Authenticate using Spring Security
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );

            System.out.println("✅ Authentication success: " + authentication.getName());

            // Generate JWT token
            String token = jwtUtil.generateToken(authentication.getName());

            // Return token in JSON format
            return ResponseEntity.ok("{\"token\": \"" + token + "\"}");

        } catch (AuthenticationException e) {
            System.out.println("❌ Authentication failed: " + e.getMessage());
            return ResponseEntity.status(403).body("Invalid credentials");
        }
    }
}
