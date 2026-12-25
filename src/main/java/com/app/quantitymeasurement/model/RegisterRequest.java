package com.app.quantitymeasurement.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// What the register page sends.
public record RegisterRequest(
        @NotBlank(message = "Enter your name")
        @Size(max = 100, message = "The name can have at most 100 characters")
        String name,

        @NotBlank(message = "Enter your email address")
        @Email(message = "Enter a valid email address")
        @Size(max = 254, message = "The email address is too long")
        String email,

        @NotNull(message = "Enter a password")
        @Size(min = 8, message = "The password needs at least 8 characters")
        String password) {

    // keeps the password out of logs
    @Override
    public String toString() {
        return "RegisterRequest[email=" + email + "]";
    }
}
