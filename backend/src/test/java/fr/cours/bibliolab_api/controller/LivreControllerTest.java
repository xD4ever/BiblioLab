package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.LivreRequest;
import fr.cours.bibliolab_api.dto.LivreResponse;
import fr.cours.bibliolab_api.entity.Livre;
import fr.cours.bibliolab_api.exception.GestionnaireGlobalExceptions;
import fr.cours.bibliolab_api.exception.RessourceIntrouvableException;
import fr.cours.bibliolab_api.service.LivreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Year;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc en mode « standalone » : le Controller et le gestionnaire d'erreurs sont testés sans démarrer Spring.
 * On vérifie les codes HTTP, le JSON du contrat et la validation ; le Service est un double Mockito.
 */
@ExtendWith(MockitoExtension.class)
class LivreControllerTest {

    private static final LivreResponse DUNE = LivreResponse.builder()
            .id(1L).title("Dune").publicationYear(1965)
            .authorId(1L).authorName("Frank Herbert")
            .themeId(1L).themeName("Science-fiction")
            .build();

    @Mock
    private LivreService bookService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        // En standalone, Spring Boot ne configure rien : on déclare le résolveur de Pageable
        // avec la même limite que application.properties (spring.data.web.pageable.max-page-size).
        PageableHandlerMethodArgumentResolver pageableResolver = new PageableHandlerMethodArgumentResolver();
        pageableResolver.setMaxPageSize(50);

        mockMvc = MockMvcBuilders.standaloneSetup(new LivreController(bookService))
                .setControllerAdvice(new GestionnaireGlobalExceptions())
                .setCustomArgumentResolvers(pageableResolver)
                .build();
    }

    @Test
    void getBooks_returns200AndPagedJsonContract() throws Exception {
        when(bookService.findAll(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(DUNE), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Dune"))
                .andExpect(jsonPath("$.content[0].publicationYear").value(1965))
                .andExpect(jsonPath("$.content[0].authorId").value(1))
                .andExpect(jsonPath("$.content[0].authorName").value("Frank Herbert"))
                .andExpect(jsonPath("$.content[0].themeId").value(1))
                .andExpect(jsonPath("$.content[0].themeName").value("Science-fiction"))
                .andExpect(jsonPath("$.page.size").value(10))
                .andExpect(jsonPath("$.page.number").value(0))
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.page.totalPages").value(1));
    }

    @Test
    void getBooks_withoutParams_usesFirstPageOfTenSortedById() throws Exception {
        when(bookService.findAll(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk());

        verify(bookService).findAll(null, null, PageRequest.of(0, 10, Sort.by("id")));
    }

    @Test
    void getBooks_withParams_passesFiltersAndPageToService() throws Exception {
        when(bookService.findAll(eq(1L), eq("dune"), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/books")
                        .param("themeId", "1")
                        .param("search", "dune")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "title,desc"))
                .andExpect(status().isOk());

        verify(bookService).findAll(1L, "dune", PageRequest.of(2, 5, Sort.by(Sort.Direction.DESC, "title")));
    }

    @Test
    void getBooks_sizeAboveMaximum_isCappedAt50() throws Exception {
        when(bookService.findAll(isNull(), isNull(), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/api/books").param("size", "1000"))
                .andExpect(status().isOk());

        verify(bookService).findAll(null, null, PageRequest.of(0, 50, Sort.by("id")));
    }

    @Test
    void getBooks_unknownSortProperty_returns400() throws Exception {
        when(bookService.findAll(isNull(), isNull(), any(Pageable.class)))
                .thenThrow(new PropertyReferenceException("prix", TypeInformation.of(Livre.class), List.of()));

        mockMvc.perform(get("/api/books").param("sort", "prix"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Paramètre invalide : sort (champ inconnu : prix)"));
    }

    @Test
    void getBook_unknownId_returns404WithErrorContract() throws Exception {
        when(bookService.findById(99L)).thenThrow(new RessourceIntrouvableException("Livre introuvable : 99"));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Livre introuvable : 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        LivreResponse created = LivreResponse.builder()
                .id(3L).title("Le Messie de Dune").publicationYear(1969)
                .authorId(1L).authorName("Frank Herbert").themeId(1L).themeName("Science-fiction")
                .build();
        when(bookService.create(any(LivreRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Le Messie de Dune", "publicationYear": 1969, "authorId": 1, "themeId": 1}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/3"))
                .andExpect(jsonPath("$.title").value("Le Messie de Dune"));
    }

    @Test
    void create_emptyTitle_returns400AndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "", "publicationYear": 1969, "authorId": 1, "themeId": 1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("title : Le titre est obligatoire"));

        verifyNoInteractions(bookService);
    }

    @Test
    void create_negativeYear_returns400() throws Exception {
        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Dune", "publicationYear": -5, "authorId": 1, "themeId": 1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("publicationYear : L'année doit être positive"));
    }

    @Test
    void create_decimalYear_returns400AndDoesNotCallService() throws Exception {
        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Dune", "publicationYear": 1965.5, "authorId": 1, "themeId": 1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("publicationYear : L'année doit être un nombre entier, sans point ni virgule"));

        verifyNoInteractions(bookService);
    }

    @Test
    void create_yearAsText_returns400() throws Exception {
        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Dune", "publicationYear": "19,65", "authorId": 1, "themeId": 1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("publicationYear : L'année doit être un nombre entier, sans point ni virgule"));

        verifyNoInteractions(bookService);
    }

    @Test
    void create_futureYear_returns400() throws Exception {
        int nextYear = Year.now().getValue() + 1;

        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Dune", "publicationYear": %d, "authorId": 1, "themeId": 1}
                        """.formatted(nextYear)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("publicationYear : L'année ne peut pas dépasser l'année en cours"));

        verifyNoInteractions(bookService);
    }

    @Test
    void create_currentYear_returns201() throws Exception {
        int currentYear = Year.now().getValue();
        LivreResponse created = LivreResponse.builder()
                .id(4L).title("Nouveauté").publicationYear(currentYear)
                .authorId(1L).authorName("Frank Herbert").themeId(1L).themeName("Science-fiction")
                .build();
        when(bookService.create(any(LivreRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Nouveauté", "publicationYear": %d, "authorId": 1, "themeId": 1}
                        """.formatted(currentYear)))
                .andExpect(status().isCreated());
    }

    @Test
    void create_unknownAuthor_returns404() throws Exception {
        when(bookService.create(any(LivreRequest.class)))
                .thenThrow(new RessourceIntrouvableException("Auteur introuvable : 99"));

        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Livre fantôme", "publicationYear": 2000, "authorId": 99, "themeId": 1}
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Auteur introuvable : 99"));
    }

    @Test
    void create_malformedJson_returns400() throws Exception {
        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("{\"title\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Le corps de la requête n'est pas un JSON valide"));
    }

    @Test
    void delete_existingBook_returns204() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService).delete(1L);
    }

    @Test
    void delete_unknownBook_returns404() throws Exception {
        doThrow(new RessourceIntrouvableException("Livre introuvable : 99")).when(bookService).delete(99L);

        mockMvc.perform(delete("/api/books/99"))
                .andExpect(status().isNotFound());
    }
}
