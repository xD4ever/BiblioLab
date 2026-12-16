package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data fabrique les requêtes à partir du nom des méthodes : findByThemeId traverse la relation theme.
 * @EntityGraph charge l'auteur et le thème dans la même requête SQL (évite le problème « N+1 »).
 */
public interface BookRepository extends JpaRepository<Book, Long> {

    @EntityGraph(attributePaths = {"author", "theme"})
    List<Book> findAll();

    @EntityGraph(attributePaths = {"author", "theme"})
    List<Book> findByThemeId(Long themeId);

    @EntityGraph(attributePaths = {"author", "theme"})
    Optional<Book> findById(Long id);
}
