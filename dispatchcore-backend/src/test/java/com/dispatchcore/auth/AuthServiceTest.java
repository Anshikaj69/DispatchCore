package com.dispatchcore.auth;

import com.dispatchcore.auth.dto.AuthResponse;
import com.dispatchcore.auth.dto.RegisterRequest;
import com.dispatchcore.auth.service.AuthService;
import com.dispatchcore.exception.DuplicateEmailException;
import com.dispatchcore.exception.InvalidCredentialsException;
import com.dispatchcore.exception.InvalidRefreshTokenException;
import com.dispatchcore.user.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Exercises AuthService against the real (H2, test-profile) persistence
 * layer — registration always yields CUSTOMER, duplicate emails are
 * rejected, wrong passwords are rejected with a generic message (no user
 * enumeration), and refresh-token rotation works as designed (ADR-029).
 *
 * @Transactional here rolls back each test's DB writes automatically —
 * no manual cleanup needed between tests.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    void registrationAlwaysCreatesACustomerRegardlessOfWhatIsRequested() {
        AuthResponse response = authService.register(
                new RegisterRequest("Jane Customer", "jane@example.com", "password123")
        );

        assertThat(response.user().role()).isEqualTo(Role.CUSTOMER);
        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    void rejectsRegistrationWithADuplicateEmail() {
        authService.register(new RegisterRequest("First", "dupe@example.com", "password123"));

        assertThatThrownBy(() ->
                authService.register(new RegisterRequest("Second", "dupe@example.com", "password123"))
        ).isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void loginSucceedsWithCorrectCredentials() {
        authService.register(new RegisterRequest("Login Test", "login@example.com", "correct-password"));

        AuthResponse response = authService.login("login@example.com", "correct-password");

        assertThat(response.user().email()).isEqualTo("login@example.com");
    }

    @Test
    void loginFailsWithWrongPasswordUsingAGenericMessage() {
        authService.register(new RegisterRequest("Wrong Pw", "wrongpw@example.com", "correct-password"));

        assertThatThrownBy(() -> authService.login("wrongpw@example.com", "incorrect-password"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void loginFailsForANonExistentEmailWithTheSameGenericMessageAsAWrongPassword() {
        // Deliberately asserting the SAME exception type + message as the
        // wrong-password case above — this is what prevents user enumeration.
        assertThatThrownBy(() -> authService.login("nobody@example.com", "whatever"))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void refreshTokenRotatesAndTheOldOneCanNoLongerBeUsed() {
        AuthResponse initial = authService.register(
                new RegisterRequest("Refresh Test", "refresh@example.com", "password123")
        );

        AuthResponse refreshed = authService.refresh(initial.refreshToken());

        assertThat(refreshed.accessToken()).isNotBlank();
        assertThat(refreshed.refreshToken()).isNotEqualTo(initial.refreshToken());

        // The original refresh token was revoked as part of rotation —
        // using it again must fail.
        assertThatThrownBy(() -> authService.refresh(initial.refreshToken()))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }

    @Test
    void logoutRevokesTheRefreshTokenSoItCanNoLongerBeUsed() {
        AuthResponse response = authService.register(
                new RegisterRequest("Logout Test", "logout@example.com", "password123")
        );

        authService.logout(response.refreshToken());

        assertThatThrownBy(() -> authService.refresh(response.refreshToken()))
                .isInstanceOf(InvalidRefreshTokenException.class);
    }
}
