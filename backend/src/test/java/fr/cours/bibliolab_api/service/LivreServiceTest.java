package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.LivreRequest;
import fr.cours.bibliolab_api.dto.LivreResponse;
import fr.cours.bibliolab_api.entity.Auteur;
import fr.cours.bibliolab_api.entity.Livre;
import fr.cours.bibliolab_api.entity.Theme;
import fr.cours.bibliolab_api.exception.RessourceIntrouvableException;
import fr.cours.bibliolab_api.mapper.LivreMapper;
import fr.cours.bibliolab_api.repository.AuteurRepository;
import fr.cours.bibliolab_api.repository.LivreRepository;
import fr.cours.bibliolab_api.repository.ThemeRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Règles du Service, sans Spring ni base : les repositories sont des doubles Mockito. */
@ExtendWith(MockitoExtension.class)
class LivreServiceTest {

    @Mock
    private LivreRepository bookRepository;
    @Mock
    private AuteurRepository authorRepository;
    @Mock
    private ThemeRepository themeRepository;

    private LivreService bookService;
    private Auteur herbert;
    private Theme scienceFiction;

    @BeforeEach
    void setUp() {
        bookService = new LivreService(bookRepository, authorRepository, themeRepository, new LivreMapper());

        herbert = new Auteur();
        herbert.setId(1L);
        herbert.setName("Frank Herbert");

        scienceFiction = new Theme();
        scienceFiction.setId(1L);
        scienceFiction.setName("Science-fiction");
    }

    private Livre dune() {
        Livre book = new Livre();
        book.setId(1L);
        book.setTitle("Dune");
        book.setPublicationYear(1965);
        book.setAuthor(herbert);
        book.setTheme(scienceFiction);
        return book;
    }

    /**
     * Rejoue la Specification transmise au repository sur des doubles JPA, puis renvoie le CriteriaBuilder :
     * on peut ainsi vérifier quelles conditions SQL le Service a demandées, sans base de données.
     */
    @SuppressWarnings("unchecked")
    private CriteriaBuilder replayCapturedSpecification() {
        ArgumentCaptor<Specification<Livre>> captor = ArgumentCaptor.forClass(Specification.class);
        verify(bookRepository).findAll(captor.capture(), any(Pageable.class));
        Root<Livre> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        captor.getValue().toPredicate(root, mock(CriteriaQuery.class), cb);
        return cb;
    }

    @SuppressWarnings("unchecked")
    private void repositoryReturns(Page<Livre> page) {
        when(bookRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
    }

    @Test
    void findAll_returnsRequestedPageAsResponses() {
        Pageable secondPage = PageRequest.of(1, 10);
        repositoryReturns(new PageImpl<>(List.of(dune()), secondPage, 11));

        Page<LivreResponse> result = bookService.findAll(null, null, secondPage);

        assertThat(result.getContent()).extracting(LivreResponse::title).containsExactly("Dune");
        assertThat(result.getContent().get(0).authorName()).isEqualTo("Frank Herbert");
        assertThat(result.getContent().get(0).themeName()).isEqualTo("Science-fiction");
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(11);
        assertThat(result.getTotalPages()).isEqualTo(2);
        verify(bookRepository).findAll(any(Specification.class), eq(secondPage));
    }

    @Test
    void findAll_withoutFilters_addsNoCondition() {
        repositoryReturns(Page.empty());

        bookService.findAll(null, null, PageRequest.of(0, 10));

        verifyNoInteractions(replayCapturedSpecification());
    }

    @Test
    void findAll_blankSearch_isIgnored() {
        repositoryReturns(Page.empty());

        bookService.findAll(null, "   ", PageRequest.of(0, 10));

        verifyNoInteractions(replayCapturedSpecification());
    }

    @Test
    void findAll_withThemeAndSearch_filtersOnThemeAndOnTitleOrAuthor() {
        repositoryReturns(Page.empty());

        bookService.findAll(1L, "  Dune ", PageRequest.of(0, 10));

        CriteriaBuilder cb = replayCapturedSpecification();
        verify(cb).equal(any(), eq(1L));
        // Deux LIKE (titre, puis nom de l'auteur), texte nettoyé et mis en minuscules.
        verify(cb, times(2)).like(any(), eq("%dune%"), eq('\\'));
    }

    @Test
    void findAll_searchWithLikeWildcard_escapesIt() {
        repositoryReturns(Page.empty());

        bookService.findAll(null, "100%", PageRequest.of(0, 10));

        verify(replayCapturedSpecification(), times(2)).like(any(), eq("%100\\%%"), eq('\\'));
    }

    @Test
    void findById_unknownId_throwsResourceNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(99L))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Livre introuvable : 99");
    }

    @Test
    void create_validRequest_trimsTitleAndReturnsResponse() {
        when(authorRepository.findById(1L)).thenReturn(Optional.of(herbert));
        when(themeRepository.findById(1L)).thenReturn(Optional.of(scienceFiction));
        when(bookRepository.save(any(Livre.class))).thenAnswer(invocation -> {
            Livre saved = invocation.getArgument(0);
            saved.setId(3L);
            return saved;
        });

        LivreResponse created = bookService.create(new LivreRequest("  Le Messie de Dune  ", 1969, 1L, 1L));

        assertThat(created.id()).isEqualTo(3L);
        assertThat(created.title()).isEqualTo("Le Messie de Dune");
        assertThat(created.authorName()).isEqualTo("Frank Herbert");
    }

    @Test
    void create_unknownAuthor_throwsResourceNotFoundAndSavesNothing() {
        when(authorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.create(new LivreRequest("Livre fantôme", 2000, 99L, 1L)))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Auteur introuvable : 99");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void update_unknownId_throwsResourceNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.update(99L, new LivreRequest("Dune", 1965, 1L, 1L)))
                .isInstanceOf(RessourceIntrouvableException.class)
                .hasMessage("Livre introuvable : 99");
        verify(bookRepository, never()).save(any());
    }

    @Test
    void delete_existingBook_deletesIt() {
        Livre dune = dune();
        when(bookRepository.findById(1L)).thenReturn(Optional.of(dune));

        bookService.delete(1L);

        verify(bookRepository).delete(dune);
    }
}
