package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.entity.RefreshToken;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceAlreadyExistsException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.TokenRefreshException;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.CustomUserDetails;
import com.example.demo.security.JwtService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenRepository refreshTokenRepository;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService,
            AuthenticationManager authenticationManager, PasswordEncoder passwordEncoder, RefreshTokenService refreshTokenService, RefreshTokenRepository refreshTokenRepository
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        String jwtToken = jwtService.generateToken(new CustomUserDetails(user));
        RefreshToken refreshToken =  refreshTokenService.generateRefreshToken(user);

        return new AuthResponse(
                user.getFirstName(),
                user.getSecondName(),
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                jwtToken,
                refreshToken.getToken()
        );
    }
    @Transactional
    public AuthResponse register(RegisterRequest request){
        if (userRepository.existsByEmail(request.email())){
            throw new ResourceAlreadyExistsException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());
        user.setRole(request.role());
        user.setFirstName(request.firstName());
        user.setSecondName(request.secondName());
        user = userRepository.save(user);

        String jwtToken = jwtService.generateToken(new CustomUserDetails(user));
        RefreshToken refreshToken =  refreshTokenService.generateRefreshToken(user);
        return new AuthResponse(

                user.getFirstName(),
                user.getSecondName(),
                user.getId(),
                user.getEmail(),
                user.getRole().name(),
                jwtToken,
                refreshToken.getToken()
        );
    }
    @Transactional
    public TokenRefreshResponse refresh(RefreshTokenRequest request){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken()).orElseThrow(() -> new TokenRefreshException("Refresh токен не найден"));
        refreshTokenService.verifyExpiration(refreshToken);
        User user = refreshToken.getUser();
        refreshTokenRepository.delete(refreshToken);
        String jwtToken = jwtService.generateToken(new CustomUserDetails(user));
        RefreshToken newRefreshToken = refreshTokenService.generateRefreshToken(user);

        return new TokenRefreshResponse(jwtToken, newRefreshToken.getToken());
    }

    @Transactional
    public void logout(RefreshTokenRequest request){
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new TokenRefreshException("Refresh токен не найден"));
        refreshTokenRepository.delete(refreshToken);
    }

    public UserResponse getCurrentUser(CustomUserDetails userDetails) {
        User user = userDetails.getUser();
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getSecondName(),
                user.getEmail(),
                user.getRole().name(),
                user.getEmergencyContact()
        );
    }

}
