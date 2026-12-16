package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.ConnexionRequest;
import fr.cours.bibliolab_api.dto.ConnexionResponse;
import fr.cours.bibliolab_api.entity.Utilisateur;
import fr.cours.bibliolab_api.repository.UtilisateurRepository;
import fr.cours.bibliolab_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthentificationService {

    private final UtilisateurRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Vérifie le mot de passe (BCrypt) puis fabrique le token.
     * Même message que l'identifiant soit inconnu ou le mot de passe faux :
     * on ne dit jamais à un inconnu lequel des deux est correct.
     */
    public ConnexionResponse login(ConnexionRequest request) {
        Utilisateur user = userRepository.findByUsername(request.username())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return new ConnexionResponse(token, user.getUsername(), user.getRole());
    }
}
