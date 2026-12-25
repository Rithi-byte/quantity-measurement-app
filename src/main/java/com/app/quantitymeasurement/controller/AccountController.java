package com.app.quantitymeasurement.controller;

import com.app.quantitymeasurement.model.RegisterRequest;
import com.app.quantitymeasurement.model.UserDTO;
import com.app.quantitymeasurement.service.AccountService;
import com.app.quantitymeasurement.service.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Accounts. Logging in and out (/login and /logout) is done by Spring Security, see SecurityConfig.
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Accounts", description = "Register, and see who is logged in")
public class AccountController {

    private final AccountService accounts;
    private final CurrentUser currentUser;
    private final boolean googleEnabled;

    public AccountController(AccountService accounts, CurrentUser currentUser,
            ObjectProvider<ClientRegistrationRepository> google) {
        this.accounts = accounts;
        this.currentUser = currentUser;
        this.googleEnabled = google.getIfAvailable() != null;
    }

    @Operation(summary = "Create an account")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDTO register(@Valid @RequestBody RegisterRequest request) {
        return UserDTO.fromEntity(accounts.register(request));
    }

    @Operation(summary = "Who is logged in")
    @GetMapping("/me")
    public UserDTO me() {
        return UserDTO.fromEntity(accounts.findByEmail(currentUser.email()));
    }

    @Operation(summary = "Which ways to log in are switched on")
    @GetMapping("/options")
    public Map<String, Boolean> options() {
        return Map.of("google", googleEnabled);
    }
}
