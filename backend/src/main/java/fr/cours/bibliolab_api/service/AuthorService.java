package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.AuthorRequest;
import fr.cours.bibliolab_api.dto.AuthorResponse;
import fr.cours.bibliolab_api.entity.Author;
import fr.cours.bibliolab_api.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Sur le modèle de ThemeService. Deux auteurs peuvent porter le même nom (homonymes). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;

    public List<AuthorResponse> findAll() {
        return authorRepository.findAllWithBookCount();
    }

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        Author author = new Author();
        author.setName(request.name().trim());
        Author saved = authorRepository.save(author);
        // Un auteur qui vient d'être créé n'a encore aucun livre.
        return new AuthorResponse(saved.getId(), saved.getName(), 0);
    }
}
