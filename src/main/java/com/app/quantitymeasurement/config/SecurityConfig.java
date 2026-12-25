package com.app.quantitymeasurement.config;

import com.app.quantitymeasurement.exception.TooManyAttemptsException;
import com.app.quantitymeasurement.service.GoogleUserService;
import com.app.quantitymeasurement.service.LoginAttempts;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

// Decides who may open what. Everything needs a login, except the addresses in OPEN.
@Configuration
public class SecurityConfig {

    private static final String LOGIN_PAGE = "/login.html";

    private static final String[] OPEN = {
        LOGIN_PAGE, "/register.html", "/auth.js", "/common.js", "/style.css", "/error",
        "/api/v1/auth/register", "/api/v1/auth/options", "/actuator/health",
        // for development: the API documentation, and the database page, which only answers this computer
        "/swagger-ui.html", "/swagger-ui/**", "/api-docs/**", "/h2-console/**"
    };

    private final LoginAttempts attempts;
    private final HandlerExceptionResolver errors;

    // the resolver passes errors on to GlobalExceptionHandler, so they get the same JSON shape
    public SecurityConfig(LoginAttempts attempts,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver errors) {
        this.attempts = attempts;
        this.errors = errors;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, GoogleUserService googleUsers,
            ObjectProvider<ClientRegistrationRepository> google) throws Exception {
        http
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(OPEN).permitAll()
                        .anyRequest().authenticated())
                // the page sends the token from the XSRF-TOKEN cookie back in a header; other websites cannot read it
                .csrf(csrf -> csrf.spa().ignoringRequestMatchers("/h2-console/**"))
                // the H2 console page is built from frames
                .headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
                .formLogin(form -> form
                        .loginPage(LOGIN_PAGE)
                        .loginProcessingUrl("/login")
                        .successHandler((request, response, user) -> {
                            attempts.succeeded(user.getName());
                            response.setStatus(HttpStatus.NO_CONTENT.value());
                        })
                        .failureHandler(this::loginFailed))
                .logout(logout -> logout
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(this::loginNeeded)
                        .accessDeniedHandler((request, response, e) ->
                                errors.resolveException(request, response, null, e)));
        if (google.getIfAvailable() != null) {
            http.oauth2Login(login -> login
                    .loginPage(LOGIN_PAGE)
                    .userInfoEndpoint(info -> info.oidcUserService(googleUsers))
                    .defaultSuccessUrl("/", true)
                    .failureHandler((request, response, e) -> response.sendRedirect(
                            LOGIN_PAGE + "?error=" + (isAccountExists(e) ? "exists" : "google"))));
        }
        return http.build();
    }

    // the same answer for a wrong password and an unknown address, so nobody can test which addresses exist
    private void loginFailed(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) {
        String email = request.getParameter("username");
        AuthenticationException answer = new BadCredentialsException("The email address or password is wrong");
        if (email != null) {
            attempts.failed(email);
            if (attempts.isBlocked(email)) {
                answer = new TooManyAttemptsException("Too many wrong tries. Wait 15 minutes and try again.");
            }
        }
        errors.resolveException(request, response, null, answer);
    }

    // programs get status 401, and people get the login page
    private void loginNeeded(HttpServletRequest request, HttpServletResponse response, AuthenticationException e)
            throws IOException {
        if (request.getRequestURI().startsWith("/api/")) {
            errors.resolveException(request, response, null, e);
        } else {
            response.sendRedirect(LOGIN_PAGE);
        }
    }

    private static boolean isAccountExists(AuthenticationException e) {
        return e instanceof OAuth2AuthenticationException problem
                && GoogleUserService.ACCOUNT_EXISTS.equals(problem.getError().getErrorCode());
    }
}
