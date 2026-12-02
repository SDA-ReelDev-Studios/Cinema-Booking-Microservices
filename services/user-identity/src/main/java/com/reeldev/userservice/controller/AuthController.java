package com.reeldev.userservice.controller;

import com.reeldev.userservice.dto.LoginRequest;
import com.reeldev.userservice.dto.RegisterRequest;
import com.reeldev.userservice.model.User;
import com.reeldev.userservice.repository.UserRepository;
import com.reeldev.userservice.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5500", "http://127.0.0.1:5500"})
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (users.existsByEmail(email)) {
            return error(HttpStatus.CONFLICT, "That email already has an account.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        try {
            users.save(user);
        } catch (DataIntegrityViolationException e) {
            // Two people registering the same email at the same moment.
            return error(HttpStatus.CONFLICT, "That email already has an account.");
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Account created. You can sign in now."));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        // Same message for "no such user" and "wrong password" so attackers cannot probe emails.
        User user = users.findByEmail(email).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            return error(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
        }

        return ResponseEntity.ok(Map.of(
                "token", jwtService.generateToken(user),
                "user", toDto(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        Long id = Long.valueOf(authentication.getName());
        return users.findById(id)
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(toDto(user)))
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Account not found."));
    }

    // Turns validation failures into the { "error": "..." } shape the page expects.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(fe -> fe.getDefaultMessage())
                .orElse("Check the details you entered.");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    private static Map<String, Object> toDto(User user) {
        return Map.of(
                "id", user.getId(),
                "fullName", user.getFullName(),
                "email", user.getEmail(),
                "role", user.getRole());
    }

    private static ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}