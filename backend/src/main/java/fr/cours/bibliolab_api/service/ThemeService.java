package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.ThemeRequest;
import fr.cours.bibliolab_api.dto.ThemeResponse;
import fr.cours.bibliolab_api.entity.Theme;
import fr.cours.bibliolab_api.exception.RessourceDejaExistanteException;
import fr.cours.bibliolab_api.repository.ThemeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ThemeService {

    private final ThemeRepository themeRepository;

    public List<ThemeResponse> findAll() {
        return themeRepository.findAll().stream()
                .map(theme -> new ThemeResponse(theme.getId(), theme.getName()))
                .toList();
    }

    /** Deux thèmes ne peuvent pas porter le même nom, sans tenir compte des majuscules. */
    @Transactional
    public ThemeResponse create(ThemeRequest request) {
        String name = request.name().trim();
        if (themeRepository.existsByNameIgnoreCase(name)) {
            throw new RessourceDejaExistanteException("Le thème existe déjà : " + name);
        }
        Theme theme = new Theme();
        theme.setName(name);
        Theme saved = themeRepository.save(theme);
        return new ThemeResponse(saved.getId(), saved.getName());
    }
}
