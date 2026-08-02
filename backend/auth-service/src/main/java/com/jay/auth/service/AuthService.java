package com.jay.auth.service;

import com.jay.auth.common.enums.Role;
import com.jay.auth.dto.request.LoginRequest;
import com.jay.auth.dto.request.SignupRequest;
import com.jay.auth.dto.response.LoginResponse;
import com.jay.auth.dto.response.SignupResponse;
import com.jay.auth.entity.User;
import com.jay.auth.exception.InvalidCredentialsException;
import com.jay.auth.exception.UserAlreadyExistsException;
import com.jay.auth.repository.UserRepository;
import com.jay.auth.security.jwt.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        
        if (existingUser.isPresent()) {
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getName(), request.getEmail(), encodedPassword, Role.USER);
        User savedUser = userRepository.save(user);

        return new SignupResponse("User registered successfully", savedUser.getId());
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        String token = jwtService.generateToken(user);
        
        return new LoginResponse(token, user.getId(), user.getName());
    }
}
