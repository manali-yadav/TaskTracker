package com.peoplestrong.tasktracker.service;

import com.peoplestrong.tasktracker.dto.JwtResponse;
import com.peoplestrong.tasktracker.dto.LoginRequest;
import com.peoplestrong.tasktracker.dto.RegisterRequest;
import com.peoplestrong.tasktracker.entity.User;
import com.peoplestrong.tasktracker.repository.UserRepository;
import com.peoplestrong.tasktracker.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public String register(RegisterRequest request) {
        try {
            log.info("Register attempt for email: {}", request.getEmail());

            if (userRepository.existsByEmail(request.getEmail())) {
                log.warn("Email already registered: {}", request.getEmail());
                throw new RuntimeException("Email already registered!");
            }

            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setRole(request.getRole());

            userRepository.save(user);

            log.info("User registered successfully: {}", request.getEmail());
            return "User registered successfully!";

        } catch (RuntimeException ex) {
            log.error("Registration failed for {}: {}",
                    request.getEmail(), ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error during registration: {}", ex.getMessage());
            throw new RuntimeException("Registration failed! Please try again.");
        }
    }

    public JwtResponse login(LoginRequest request) {
        try {
            log.info("Login attempt for email: {}", request.getEmail());

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String token = jwtUtils.generateToken(request.getEmail());

            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found!"));

            log.info("Login successful for: {}", request.getEmail());

            return new JwtResponse(
                    token,
                    user.getName(),
                    user.getEmail(),
                    user.getRole()
            );

        } catch (BadCredentialsException ex) {
            log.warn("Invalid credentials for: {}", request.getEmail());
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Login failed for {}: {}",
                    request.getEmail(), ex.getMessage());
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected error during login: {}", ex.getMessage());
            throw new RuntimeException("Login failed! Please try again.");
        }
    }
}