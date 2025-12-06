package com.abdur.uber.entity;

import com.abdur.uber.enums.AccountRole;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "user_accounts")
public class UserAccount {

    @Id
    private String accountId;

    @Indexed(unique = true)
    private String emailAddress;

    private String hashedPassword;

    private String fullName;

    private String phoneNumber;

    private AccountRole accountRole;

    private boolean isActive;

    @CreatedDate
    private LocalDateTime registeredAt;

    private LocalDateTime lastLoginAt;
}
