package com.harishreddyn.smartcanteen.services;

import com.harishreddyn.smartcanteen.config.JwtUtil;
import com.harishreddyn.smartcanteen.models.User;
import com.harishreddyn.smartcanteen.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, String> register(
            String name,
            String email,
            String password
    ) {
        if (name == null || name.isBlank() ||
                email == null || email.isBlank() ||
                password == null || password.isBlank()) {
            throw new RuntimeException("All fields required");
        }

        if (password.length() < 6) {
            throw new RuntimeException(
                    "Password must be at least 6 characters"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("User already exists");
        }

        String hashedPassword = passwordEncoder.encode(password);

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(hashedPassword);
        user.setRole("user");

        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully");
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        return response;
    }

    public Map<String, String> login(String email, String password) {

        if (email == null || email.isBlank() ||
                password == null || password.isBlank()) {
            throw new RuntimeException("Email and password required");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        boolean isMatch = passwordEncoder.matches(
                password,
                user.getPassword()
        );

        if (!isMatch) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(
                user.getId().toString()
        );

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("message", "Login successful");
        return response;
    }
}