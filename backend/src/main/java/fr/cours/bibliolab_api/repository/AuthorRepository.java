package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.dto.AuthorResponse;
import fr.cours.bibliolab_api.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    /**
     * Tous les auteurs avec leur nombre de livres, en une seule requête SQL.
     * LEFT JOIN : un auteur sans livre apparaît avec 0. « select new » construit directement le DTO.
     */
    @Query("""
            select new fr.cours.bibliolab_api.dto.AuthorResponse(a.id, a.name, count(b))
            from Author a left join Book b on b.author = a
            group by a.id, a.name
            order by a.id
            """)
    List<AuthorResponse> findAllWithBookCount();
}
