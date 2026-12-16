package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

/**
 * JpaSpecificationExecutor ajoute findAll(Specification, Pageable) : filtres (BookSpecifications) + pagination.
 * Pageable devient « LIMIT / OFFSET » et « ORDER BY » en SQL ; Spring Data lance aussi un COUNT pour le total.
 * @EntityGraph charge l'auteur et le thème dans la même requête SQL (évite le problème « N+1 »).
 */
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    @Override
    @EntityGraph(attributePaths = {"author", "theme"})
    Page<Book> findAll(Specification<Book> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"author", "theme"})
    Optional<Book> findById(Long id);
}
