package com.app.quantitymeasurement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.app.quantitymeasurement.exception.AccountException;
import com.app.quantitymeasurement.model.RegisterRequest;
import com.app.quantitymeasurement.model.UserAccount;
import com.app.quantitymeasurement.repository.UserAccountRepository;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

// Uses the real database layer, so the unique email address is tested too.
@DataJpaTest
class AccountServiceTest {

    private static final RegisterRequest ASHA = new RegisterRequest(" Asha ", "Asha@Example.com", "correct horse");

    @Autowired
    private UserAccountRepository repository;

    private final LoginAttempts attempts = new LoginAttempts();
    private AccountService accounts;
    private GoogleUserService google;

    @BeforeEach
    void createServices() {
        accounts = new AccountService(repository, new BCryptPasswordEncoder(4), attempts);
        google = new GoogleUserService(accounts);
    }

    private static OidcUser googleUser(String id, String email, boolean verified) {
        Map<String, Object> claims = Map.of("sub", id, "email", email, "email_verified", verified, "name", "Ravi");
        OidcIdToken token = new OidcIdToken("token", Instant.now(), Instant.now().plusSeconds(60), claims);
        return new DefaultOidcUser(AuthorityUtils.NO_AUTHORITIES, token);
    }

    @Test
    void testRegister_SavesHashAndNotPassword() {
        UserAccount saved = accounts.register(ASHA);
        assertEquals("Asha", saved.getName());
        assertEquals("asha@example.com", saved.getEmail());
        assertNotEquals("correct horse", saved.getPasswordHash());
        assertTrue(new BCryptPasswordEncoder().matches("correct horse", saved.getPasswordHash()));
        assertFalse(ASHA.toString().contains("correct horse"));
    }

    @Test
    void testRegister_SameAddressTwice() {
        accounts.register(ASHA);
        AccountException error = assertThrows(AccountException.class,
                () -> accounts.register(new RegisterRequest("Other", "ASHA@example.com", "another password")));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
    }

    @Test
    void testRegister_PasswordTooLongForBCrypt() {
        AccountException error = assertThrows(AccountException.class,
                () -> accounts.register(new RegisterRequest("Asha", "asha@example.com", "x".repeat(73))));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
    }

    @Test
    void testLoadUser() {
        accounts.register(ASHA);
        assertTrue(accounts.loadUserByUsername("ASHA@example.com").isAccountNonLocked());
        for (int i = 0; i < 5; i++) {
            attempts.failed("asha@example.com");
        }
        assertFalse(accounts.loadUserByUsername("asha@example.com").isAccountNonLocked());
        assertThrows(UsernameNotFoundException.class, () -> accounts.loadUserByUsername("nobody@example.com"));
    }

    @Test
    void testGoogle_CreatesAccountOnce() {
        assertEquals("ravi@example.com", google.connect(googleUser("g1", "Ravi@example.com", true)).getName());
        google.connect(googleUser("g1", "Ravi@example.com", true));
        assertEquals(1, repository.count());
        assertNull(repository.findByGoogleId("g1").orElseThrow().getPasswordHash());
        // a Google account has no password, so the password login must refuse it
        assertThrows(UsernameNotFoundException.class, () -> accounts.loadUserByUsername("ravi@example.com"));
    }

    @Test
    void testGoogle_DoesNotTakeOverPasswordAccount() {
        accounts.register(ASHA);
        OAuth2AuthenticationException error = assertThrows(OAuth2AuthenticationException.class,
                () -> google.connect(googleUser("g2", "asha@example.com", true)));
        assertEquals(GoogleUserService.ACCOUNT_EXISTS, error.getError().getErrorCode());
    }

    @Test
    void testGoogle_AddressMustBeVerified() {
        assertThrows(OAuth2AuthenticationException.class,
                () -> google.connect(googleUser("g3", "new@example.com", false)));
        assertEquals(0, repository.count());
    }
}
