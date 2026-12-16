package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.LoginRequest;
import fr.cours.bibliolab_api.dto.LoginResponse;
import fr.cours.bibliolab_api.entity.AppUser;
import fr.cours.bibliolab_api.repository.UserRepository;
import fr.cours.bibliolab_api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private AuthService authService;

    private AppUser admin() {
        AppUser user = new AppUser();
        user.setUsername("admin");
        user.setPasswordHash("hash");
        user.setRole("ADMIN");
        return user;
    }

    @Test
    void login_validCredentials_returnsToken() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin()));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.generateToken("admin", "ADMIN")).thenReturn("jwt-token");

        LoginResponse response = authService.login(new LoginRequest("admin", "secret"));

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.username()).isEqualTo("admin");
        assertThat(response.role()).isEqualTo("ADMIN");
    }

    @Test
    void login_wrongPassword_throwsBadCredentialsAndCreatesNoToken() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin()));
        when(passwordEncoder.matches("mauvais", "hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "mauvais")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Identifiants invalides");

        verifyNoInteractions(jwtService);
    }

    @Test
    void login_unknownUser_throwsBadCredentials() {
        when(userRepository.findByUsername("inconnu")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("inconnu", "x")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Identifiants invalides");

        verifyNoInteractions(passwordEncoder, jwtService);
    }
}
