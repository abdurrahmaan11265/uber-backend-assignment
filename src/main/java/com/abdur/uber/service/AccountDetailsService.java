package com.abdur.uber.service;

import com.abdur.uber.entity.UserAccount;
import com.abdur.uber.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String emailAddress) throws UsernameNotFoundException {
        UserAccount account = userAccountRepository.findByEmailAddress(emailAddress)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Account not found with email: " + emailAddress
                ));

        return User.builder()
                .username(account.getEmailAddress())
                .password(account.getHashedPassword())
                .roles(account.getAccountRole().name())
                .disabled(!account.isActive())
                .build();
    }
}
