package com.app.quantitymeasurement.service;

import com.app.quantitymeasurement.exception.AccountException;
import com.app.quantitymeasurement.model.UserAccount;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

// Called after Google has confirmed who the person is. Connects them to an account of this application.
@Service
public class GoogleUserService extends OidcUserService {

    public static final String ACCOUNT_EXISTS = "account_exists";

    private final AccountService accounts;

    public GoogleUserService(AccountService accounts) {
        this.accounts = accounts;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest request) {
        return connect(super.loadUser(request));
    }

    OidcUser connect(OidcUser user) {
        if (user.getEmail() == null || !Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new OAuth2AuthenticationException("email_not_verified");
        }
        try {
            UserAccount account = accounts.signInWithGoogle(user.getSubject(), user.getEmail(), user.getFullName());
            return new GoogleUser(user, account.getEmail());
        } catch (AccountException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error(ACCOUNT_EXISTS), e.getMessage(), e);
        }
    }

    // the same name as in a password login: the email address of the account
    private static class GoogleUser extends DefaultOidcUser {

        private final String accountEmail;

        GoogleUser(OidcUser user, String accountEmail) {
            super(AuthorityUtils.createAuthorityList("ROLE_USER"), user.getIdToken(), user.getUserInfo());
            this.accountEmail = accountEmail;
        }

        @Override
        public String getName() {
            return accountEmail;
        }
    }
}
