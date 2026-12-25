package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.exception.AccountException;
import com.app.quantitymeasurement.model.RegisterRequest;
import com.app.quantitymeasurement.model.UserAccount;
import com.app.quantitymeasurement.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Creates accounts and finds them again when someone logs in.
@Service
public class AccountService implements UserDetailsService {

    // BCrypt cannot use more than this
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttempts attempts;

    public AccountService(UserAccountRepository repository, PasswordEncoder passwordEncoder, LoginAttempts attempts) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.attempts = attempts;
    }

    public static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** Creates an account with a password. Only the hash of the password is saved. */
    public UserAccount register(RegisterRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new AccountException(HttpStatus.BAD_REQUEST, "The password is too long");
        }
        UserAccount account = new UserAccount();
        account.setName(request.name().trim());
        account.setEmail(normalize(request.email()));
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        return saveNew(account);
    }

    /**
     * Finds the account of a Google user, or creates it the first time. An address that was registered with a
     * password is refused: nobody checked that the address belonged to the person who registered it.
     */
    public UserAccount signInWithGoogle(String googleId, String email, String name) {
        return repository.findByGoogleId(googleId).orElseGet(() -> {
            UserAccount account = new UserAccount();
            account.setGoogleId(googleId);
            account.setEmail(normalize(email));
            account.setName(name == null || name.isBlank() ? email : name);
            return saveNew(account);
        });
    }

    public UserAccount findByEmail(String email) {
        return repository.findByEmail(normalize(email))
                .orElseThrow(() -> new AccountException(HttpStatus.NOT_FOUND, "This account no longer exists"));
    }

    // Spring Security calls this during a login, and then compares the passwords itself
    @Override
    public UserDetails loadUserByUsername(String email) {
        UserAccount account = repository.findByEmail(normalize(email))
                .filter(found -> found.getPasswordHash() != null)
                .orElseThrow(() -> new UsernameNotFoundException("No password account for this address"));
        return User.withUsername(account.getEmail())
                .password(account.getPasswordHash())
                .roles("USER")
                .accountLocked(attempts.isBlocked(account.getEmail()))
                .build();
    }

    private UserAccount saveNew(UserAccount account) {
        if (repository.existsByEmail(account.getEmail())) {
            throw alreadyUsed();
        }
        try {
            return repository.saveAndFlush(account);
        } catch (DataIntegrityViolationException e) {
            // someone else registered the same address a moment ago
            throw alreadyUsed();
        }
    }

    private static AccountException alreadyUsed() {
        return new AccountException(HttpStatus.CONFLICT, "An account with this email address already exists");
    }
}
