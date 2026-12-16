package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.entity.Theme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ThemeRepository extends JpaRepository<Theme, Long> {

    boolean existsByNameIgnoreCase(String name);
}
