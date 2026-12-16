package fr.cours.bibliolab_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table book. Plusieurs livres peuvent référencer le même auteur et le même thème (ManyToOne).
 * authorName et themeName ne sont pas des colonnes de book : ils viennent des entités liées.
 * Les identifiants sont générés par la base (GENERATED ALWAYS AS IDENTITY) : on ne fournit jamais l'id.
 */
@Entity
@Table(name = "book")
@Getter
@Setter
@NoArgsConstructor
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    // SQL : publication_year ; Java / JSON : publicationYear. Le mapping est explicite.
    @Column(name = "publication_year")
    private Integer publicationYear;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Auteur author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theme_id", nullable = false)
    private Theme theme;
}
