package fr.cours.bibliolab_api.controller;

import fr.cours.bibliolab_api.dto.BookRequest;
import fr.cours.bibliolab_api.dto.BookResponse;
import fr.cours.bibliolab_api.exception.GlobalExceptionHandler;
import fr.cours.bibliolab_api.exception.ResourceNotFoundException;
import fr.cours.bibliolab_api.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Year;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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
class BookControllerTest {

    private static final BookResponse DUNE = BookResponse.builder()
            .id(1L).title("Dune").publicationYear(1965)
            .authorId(1L).authorName("Frank Herbert")
            .themeId(1L).themeName("Science-fiction")
            .build();

    @Mock
    private BookService bookService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new BookController(bookService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getBooks_returns200AndJsonContract() throws Exception {
        when(bookService.findAll(null)).thenReturn(List.of(DUNE));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title").value("Dune"))
                .andExpect(jsonPath("$[0].publicationYear").value(1965))
                .andExpect(jsonPath("$[0].authorId").value(1))
                .andExpect(jsonPath("$[0].authorName").value("Frank Herbert"))
                .andExpect(jsonPath("$[0].themeId").value(1))
                .andExpect(jsonPath("$[0].themeName").value("Science-fiction"));
    }

    @Test
    void getBooks_withThemeId_passesFilterToService() throws Exception {
        when(bookService.findAll(1L)).thenReturn(List.of(DUNE));

        mockMvc.perform(get("/api/books").param("themeId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void getBook_unknownId_returns404WithErrorContract() throws Exception {
        when(bookService.findById(99L)).thenThrow(new ResourceNotFoundException("Livre introuvable : 99"));

        mockMvc.perform(get("/api/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Livre introuvable : 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void create_validRequest_returns201WithLocation() throws Exception {
        BookResponse created = BookResponse.builder()
                .id(3L).title("Le Messie de Dune").publicationYear(1969)
                .authorId(1L).authorName("Frank Herbert").themeId(1L).themeName("Science-fiction")
                .build();
        when(bookService.create(any(BookRequest.class))).thenReturn(created);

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
        BookResponse created = BookResponse.builder()
                .id(4L).title("Nouveauté").publicationYear(currentYear)
                .authorId(1L).authorName("Frank Herbert").themeId(1L).themeName("Science-fiction")
                .build();
        when(bookService.create(any(BookRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/books").contentType(APPLICATION_JSON).content("""
                        {"title": "Nouveauté", "publicationYear": %d, "authorId": 1, "themeId": 1}
                        """.formatted(currentYear)))
                .andExpect(status().isCreated());
    }

    @Test
    void create_unknownAuthor_returns404() throws Exception {
        when(bookService.create(any(BookRequest.class)))
                .thenThrow(new ResourceNotFoundException("Auteur introuvable : 99"));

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
        doThrow(new ResourceNotFoundException("Livre introuvable : 99")).when(bookService).delete(99L);

        mockMvc.perform(delete("/api/books/99"))
                .andExpect(status().isNotFound());
    }
}
