package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Book;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Charge l'auteur et le thème dans la même requête SQL (évite le problème « N+1 »).
    @EntityGraph(attributePaths = {"author", "theme"})
    List<Book> findAll();
}
