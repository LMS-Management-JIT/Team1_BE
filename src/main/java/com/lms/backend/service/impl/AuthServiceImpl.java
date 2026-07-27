package com.lms.backend.service.impl;

import com.lms.backend.dto.response.AccessTokenResponse;
import com.lms.backend.dto.request.LoginRequest;
import com.lms.backend.dto.LoginResult;
import com.lms.backend.dto.response.UserResponse;
import com.lms.backend.entity.AccountEntity;
import com.lms.backend.entity.ProfileEntity;
import com.lms.backend.entity.RefreshTokenEntity;
import com.lms.backend.repository.AccountRepository;
import com.lms.backend.repository.ProfileRepository;
import com.lms.backend.repository.RoleRepository;
import com.lms.backend.security.JwtUtil;
import com.lms.backend.service.IAuthService;
import com.lms.backend.service.IRefreshTokenService;
import com.lms.backend.service.IStudentService;
import com.lms.backend.exception.ResourceNotFoundException;

import java.util.concurrent.ExecutionException;
import java.util.logging.Logger;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.lms.backend.utils.OneSignalIdentityUtil;
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements IAuthService {
    private static final Logger log = Logger.getLogger(AuthServiceImpl.class.getName());
    @Value("${jwt.expiration}")
    private long accessTokenTtlSeconds;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final IRefreshTokenService refreshTokenService;
    private final IStudentService studentService;

    @Override
    public LoginResult login(LoginRequest request, String userAgent) throws ExecutionException, InterruptedException {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
        AccountEntity account = accountRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        String accessToken = jwtUtil.generateToken(userDetails);
        RefreshTokenEntity refreshTokenEntity = refreshTokenService.createRefreshToken(account, userAgent);
        log.info("User " + account.getEmail() + " logged in");

        String studentId = null;
        try {
            studentId = studentService.findStudentIdByAccountId(account.getId());
        } catch (ResourceNotFoundException e) {
            studentId = null;
        }

        AccessTokenResponse tokenResponse = new AccessTokenResponse(accessToken, accessTokenTtlSeconds, studentId);
        // BỔ SUNG: gắn hash để FE dùng cho OneSignal Identity Verification
        tokenResponse.setOneSignalHash(OneSignalIdentityUtil.generateExternalIdHash(account.getId()));

        return new LoginResult(tokenResponse, refreshTokenEntity.getToken());
        return new LoginResult(
                new AccessTokenResponse(accessToken, accessTokenTtlSeconds, studentId),
                refreshTokenEntity.getToken()
        );

    }

    @Override
    public LoginResult refresh(String refreshTokenValue, String userAgent) {
        RefreshTokenEntity refreshTokenEntity = refreshTokenService.rotateRefreshToken(refreshTokenValue, userAgent);
        AccountEntity account = refreshTokenEntity.getAccount();
        UserDetails userDetails = userDetailsService.loadUserByUsername(account.getEmail());
        String accessToken = jwtUtil.generateToken(userDetails);

        log.info("Token refreshed for: " + account.getEmail());

        String studentId = null;
        try {
            studentId = studentService.findStudentIdByAccountId(account.getId());
        } catch (ResourceNotFoundException e) {
            studentId = null;
        }

        AccessTokenResponse tokenResponse = new AccessTokenResponse(accessToken, accessTokenTtlSeconds, account.getEmail(), account.getRoleId(), studentId);
        // BỔ SUNG
        tokenResponse.setOneSignalHash(OneSignalIdentityUtil.generateExternalIdHash(account.getId()));

        return new LoginResult(tokenResponse, refreshTokenEntity.getToken());
        return new LoginResult(
                new AccessTokenResponse(accessToken, accessTokenTtlSeconds, account.getEmail(), account.getRoleId(), studentId),
                refreshTokenEntity.getToken()
        );
    }

    @Override
    public void logout(String username) {
        AccountEntity account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("Account not found"));
        refreshTokenService.revokeAllTokens(account);
        log.info("User " + username + " logged out");
    }

    @SneakyThrows
    @Override
    public UserResponse getCurrentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new IllegalStateException("Account not found"));

        String role = roleRepository.findById(account.getRoleId())
                .orElseThrow(() -> new IllegalStateException("Role not found"))
                .getName();

        String studentId = null;
        try {
            studentId = studentService.findStudentIdByAccountId(account.getId());
        } catch (ResourceNotFoundException e) {
            studentId = null;
        }

        String fullName = null;
        try {
            ProfileEntity profile = profileRepository.findByAccountId(account.getId());
            if (profile != null) {
                fullName = profile.getFullName();
            }
        } catch (Exception e) {
            fullName = null;
        }

        return UserResponse.builder()
                .id(account.getId())
                .studentId(studentId)
                .username(fullName != null && !fullName.isBlank() ? fullName : account.getEmail()) // >>> ĐỔI
                .email(account.getEmail())
                .role(role)
                .createdAt(account.getCreateDate())
                .build();
    }
}