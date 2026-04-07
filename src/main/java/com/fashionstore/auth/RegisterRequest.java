package com.fashionstore.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    @Email
    private String email;

    @Size(min = 6)
    private String password;

    private String role;
}
