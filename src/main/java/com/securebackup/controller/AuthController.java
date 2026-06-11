package com.securebackup.controller;

import com.securebackup.dto.AuthRequest;
import com.securebackup.dto.AuthResponse;
import com.securebackup.dto.MessageResponse;
import com.securebackup.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<MessageResponse> signup(@RequestBody AuthRequest request) {
        validateAuthRequest(request);

        String message = authService.signup(request.getUsername().trim(), request.getPassword());
        return ResponseEntity.ok(new MessageResponse(message));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        validateAuthRequest(request);

        String username = request.getUsername().trim();
        String token = authService.login(username, request.getPassword());

        return ResponseEntity.ok(new AuthResponse("Login successful", token, username));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<MessageResponse> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(ex.getMessage()));
    }

    private void validateAuthRequest(AuthRequest request) {
        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new RuntimeException("Username and password are required");
        }

        if (request.getUsername().trim().length() < 3) {
            throw new RuntimeException("Username must be at least 3 characters");
        }

        if (request.getPassword().length() < 4) {
            throw new RuntimeException("Password must be at least 4 characters");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
