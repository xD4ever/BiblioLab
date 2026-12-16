package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.AuteurRequest;
import fr.cours.bibliolab_api.dto.AuteurResponse;
import fr.cours.bibliolab_api.entity.Auteur;
import fr.cours.bibliolab_api.repository.AuteurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Sur le modèle de ThemeService. Deux auteurs peuvent porter le même nom (homonymes). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuteurService {

    private final AuteurRepository authorRepository;

    public List<AuteurResponse> findAll() {
        return authorRepository.findAllWithBookCount();
    }

    @Transactional
    public AuteurResponse create(AuteurRequest request) {
        Auteur author = new Auteur();
        author.setName(request.name().trim());
        Auteur saved = authorRepository.save(author);
        // Un auteur qui vient d'être créé n'a encore aucun livre.
        return new AuteurResponse(saved.getId(), saved.getName(), 0);
    }
}
