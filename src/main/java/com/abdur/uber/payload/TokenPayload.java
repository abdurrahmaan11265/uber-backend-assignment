package com.abdur.uber.payload;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenPayload {

    private String accessToken;

    private String tokenType;

    private long expiresInMs;

    private String accountId;

    private String emailAddress;

    private String accountRole;
}
