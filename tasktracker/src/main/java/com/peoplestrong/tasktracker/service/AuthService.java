package com.peoplestrong.tasktracker.service;

import com.peoplestrong.tasktracker.dto.JwtResponse;
import com.peoplestrong.tasktracker.dto.LoginRequest;
import com.peoplestrong.tasktracker.dto.RegisterRequest;
import com.peoplestrong.tasktracker.entity.User;
import com.peoplestrong.tasktracker.repository.UserRepository;
import com.peoplestrong.tasktracker.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public String register(RegisterRequest request) {

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        // Create new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        userRepository.save(user);

        return "User registered successfully!";
    }

    public JwtResponse login(LoginRequest request) {

        // Authenticate user
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // If authentication successful generate token
        String token = jwtUtils.generateToken(request.getEmail());

        // Get user details from DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found!"));

        return new JwtResponse(
                token,
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}