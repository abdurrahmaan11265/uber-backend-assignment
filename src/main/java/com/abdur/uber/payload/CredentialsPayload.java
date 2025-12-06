package com.abdur.uber.payload;

import com.abdur.uber.enums.AccountRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CredentialsPayload {

    @NotBlank(message = "Email address is mandatory")
    @Email(message = "Please provide a valid email address")
    private String emailAddress;

    @NotBlank(message = "Password is mandatory")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String fullName;

    private String phoneNumber;

    private AccountRole accountRole;
}
