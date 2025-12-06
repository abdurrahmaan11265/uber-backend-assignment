package com.abdur.uber.service;

import com.abdur.uber.entity.DriverProfile;
import com.abdur.uber.entity.UserAccount;
import com.abdur.uber.enums.AccountRole;
import com.abdur.uber.exception.DuplicateResourceException;
import com.abdur.uber.exception.InvalidCredentialsException;
import com.abdur.uber.payload.CredentialsPayload;
import com.abdur.uber.payload.TokenPayload;
import com.abdur.uber.repository.DriverProfileRepository;
import com.abdur.uber.repository.UserAccountRepository;
import com.abdur.uber.security.TokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class IdentityService {

    private final UserAccountRepository userAccountRepository;
    private final DriverProfileRepository driverProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public TokenPayload registerAccount(CredentialsPayload credentials) {
        if (userAccountRepository.existsByEmailAddress(credentials.getEmailAddress())) {
            throw new DuplicateResourceException("Email address is already registered");
        }

        AccountRole role = credentials.getAccountRole() != null
                ? credentials.getAccountRole()
                : AccountRole.RIDER;

        UserAccount newAccount = UserAccount.builder()
                .emailAddress(credentials.getEmailAddress())
                .hashedPassword(passwordEncoder.encode(credentials.getPassword()))
                .fullName(credentials.getFullName())
                .phoneNumber(credentials.getPhoneNumber())
                .accountRole(role)
                .isActive(true)
                .registeredAt(LocalDateTime.now())
                .build();

        UserAccount savedAccount = userAccountRepository.save(newAccount);

        if (role == AccountRole.DRIVER) {
            createDriverProfile(savedAccount.getAccountId());
        }

        String accessToken = tokenProvider.generateAccessToken(
                savedAccount.getEmailAddress(),
                savedAccount.getAccountRole().name()
        );

        return buildTokenPayload(accessToken, savedAccount);
    }

    public TokenPayload authenticateAccount(CredentialsPayload credentials) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            credentials.getEmailAddress(),
                            credentials.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        UserAccount account = userAccountRepository.findByEmailAddress(credentials.getEmailAddress())
                .orElseThrow(() -> new InvalidCredentialsException("Account not found"));

        account.setLastLoginAt(LocalDateTime.now());
        userAccountRepository.save(account);

        String accessToken = tokenProvider.generateAccessToken(
                account.getEmailAddress(),
                account.getAccountRole().name()
        );

        return buildTokenPayload(accessToken, account);
    }

    private void createDriverProfile(String userAccountId) {
        DriverProfile driverProfile = DriverProfile.builder()
                .userAccountId(userAccountId)
                .available(false)
                .averageRating(0.0)
                .totalTripsCompleted(0)
                .totalEarnings(0.0)
                .build();

        driverProfileRepository.save(driverProfile);
    }

    private TokenPayload buildTokenPayload(String accessToken, UserAccount account) {
        return TokenPayload.builder()
                .accessToken(accessToken)
                .tokenType("Bearer")
                .expiresInMs(tokenProvider.getTokenValidityMs())
                .accountId(account.getAccountId())
                .emailAddress(account.getEmailAddress())
                .accountRole(account.getAccountRole().name())
                .build();
    }
}
