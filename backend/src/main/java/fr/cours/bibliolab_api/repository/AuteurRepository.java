package fr.cours.bibliolab_api.repository;

import fr.cours.bibliolab_api.dto.AuteurResponse;
import fr.cours.bibliolab_api.entity.Auteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AuteurRepository extends JpaRepository<Auteur, Long> {

    /**
     * Tous les auteurs avec leur nombre de livres, en une seule requête SQL.
     * LEFT JOIN : un auteur sans livre apparaît avec 0. « select new » construit directement le DTO.
     */
    @Query("""
            select new fr.cours.bibliolab_api.dto.AuteurResponse(a.id, a.name, count(b))
            from Auteur a left join Livre b on b.author = a
            group by a.id, a.name
            order by a.id
            """)
    List<AuteurResponse> findAllWithBookCount();
}
