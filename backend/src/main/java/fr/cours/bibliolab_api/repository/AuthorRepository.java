package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
