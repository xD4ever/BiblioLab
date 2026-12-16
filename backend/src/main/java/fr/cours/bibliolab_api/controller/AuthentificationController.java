package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.ConnexionRequest;
import fr.cours.bibliolab_api.dto.ConnexionResponse;
import fr.cours.bibliolab_api.service.AuthentificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthentificationController {

    private final AuthentificationService authService;

    /** POST /api/auth/login → 200 { token, username, role }, 400, 401 */
    @PostMapping("/login")
    public ConnexionResponse login(@Valid @RequestBody ConnexionRequest request) {
        return authService.login(request);
    }
}
