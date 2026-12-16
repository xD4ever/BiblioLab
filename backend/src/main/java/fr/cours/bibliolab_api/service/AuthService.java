package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.LoginRequest;
import fr.cours.bibliolab_api.dto.LoginResponse;
import fr.cours.bibliolab_api.entity.AppUser;
import fr.cours.bibliolab_api.repository.UserRepository;
import fr.cours.bibliolab_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Vérifie le mot de passe (BCrypt) puis fabrique le token.
     * Même message que l'identifiant soit inconnu ou le mot de passe faux :
     * on ne dit jamais à un inconnu lequel des deux est correct.
     */
    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.username())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new LoginResponse(token, user.getUsername(), user.getRole());
    }
}
