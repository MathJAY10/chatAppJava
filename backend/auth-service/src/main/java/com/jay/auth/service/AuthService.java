package com.jay.auth.service;

import com.jay.auth.common.enums.Role;
import com.jay.auth.dto.request.LoginRequest;
import com.jay.auth.dto.request.LogoutRequest;
import com.jay.auth.dto.request.RefreshTokenRequest;
import com.jay.auth.dto.request.SignupRequest;
import com.jay.auth.dto.response.LoginResponse;
import com.jay.auth.dto.response.RefreshTokenResponse;
import com.jay.auth.dto.response.SignupResponse;
import com.jay.auth.entity.RefreshToken;
import com.jay.auth.entity.User;
import com.jay.auth.exception.InvalidCredentialsException;
import com.jay.auth.exception.UserAlreadyExistsException;
import com.jay.auth.repository.UserRepository;
import com.jay.auth.security.jwt.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, 
                       JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public SignupResponse signup(SignupRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        
        if (existingUser.isPresent()) {
            log.warn("Signup failed: User with email {} already exists.", request.getEmail());
            throw new UserAlreadyExistsException("User with email " + request.getEmail() + " already exists.");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = new User(request.getName(), request.getEmail(), encodedPassword, Role.USER);
        User savedUser = userRepository.save(user);

        log.info("User registered successfully with email: {}", request.getEmail());
        return new SignupResponse("User registered successfully", savedUser.getId());
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: Unknown email {}", request.getEmail());
                    return new InvalidCredentialsException("Invalid email or password.");
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed: Invalid password for email {}", request.getEmail());
            throw new InvalidCredentialsException("Invalid email or password.");
        }

        String accessToken = jwtService.generateToken(user);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
        
        log.info("User logged in successfully: {}", request.getEmail());
        return new LoginResponse(accessToken, refreshToken.getToken(), user.getId(), user.getName());
    }

    @Transactional
    public RefreshTokenResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.findByToken(request.getRefreshToken());
        refreshToken = refreshTokenService.verifyExpiration(refreshToken);
        User user = refreshToken.getUser();
        String accessToken = jwtService.generateToken(user);
        return new RefreshTokenResponse(accessToken);
    }

    @Transactional
    public void logout(LogoutRequest request) {
        refreshTokenService.deleteByToken(request.getRefreshToken());
        log.info("User logged out successfully");
    }
}


