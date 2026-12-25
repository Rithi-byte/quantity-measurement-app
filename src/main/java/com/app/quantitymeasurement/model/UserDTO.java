package com.app.quantitymeasurement.model;

// The part of an account that the web page may see.
public record UserDTO(String name, String email) {

    public static UserDTO fromEntity(UserAccount account) {
        return new UserDTO(account.getName(), account.getEmail());
    }
}
