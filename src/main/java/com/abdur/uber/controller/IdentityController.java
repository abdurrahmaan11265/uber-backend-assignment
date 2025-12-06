package com.abdur.uber.controller;

import com.abdur.uber.payload.CredentialsPayload;
import com.abdur.uber.payload.TokenPayload;
import com.abdur.uber.service.IdentityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/identity")
@RequiredArgsConstructor
public class IdentityController {

    private final IdentityService identityService;

    @PostMapping("/register")
    public ResponseEntity<TokenPayload> registerAccount(
            @Valid @RequestBody CredentialsPayload credentials) {
        TokenPayload tokenPayload = identityService.registerAccount(credentials);
        return new ResponseEntity<>(tokenPayload, HttpStatus.CREATED);
    }

    @PostMapping("/authenticate")
    public ResponseEntity<TokenPayload> authenticateAccount(
            @Valid @RequestBody CredentialsPayload credentials) {
        TokenPayload tokenPayload = identityService.authenticateAccount(credentials);
        return ResponseEntity.ok(tokenPayload);
    }
}
