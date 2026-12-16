package fr.cours.bibliolab_api.service;

import fr.cours.bibliolab_api.dto.ThemeRequest;
import fr.cours.bibliolab_api.dto.ThemeResponse;
import fr.cours.bibliolab_api.entity.Theme;
import fr.cours.bibliolab_api.exception.RessourceDejaExistanteException;
import fr.cours.bibliolab_api.repository.ThemeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ThemeServiceTest {

    @Mock
    private ThemeRepository themeRepository;
    @InjectMocks
    private ThemeService themeService;

    @Test
    void create_newName_savesTrimmedTheme() {
        when(themeRepository.existsByNameIgnoreCase("Policier")).thenReturn(false);
        when(themeRepository.save(any(Theme.class))).thenAnswer(invocation -> {
            Theme saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        ThemeResponse created = themeService.create(new ThemeRequest("  Policier "));

        assertThat(created).isEqualTo(new ThemeResponse(2L, "Policier"));
    }

    @Test
    void create_existingName_throwsDuplicateResourceAndSavesNothing() {
        when(themeRepository.existsByNameIgnoreCase("Science-fiction")).thenReturn(true);

        assertThatThrownBy(() -> themeService.create(new ThemeRequest("Science-fiction")))
                .isInstanceOf(RessourceDejaExistanteException.class)
                .hasMessage("Le thème existe déjà : Science-fiction");
        verify(themeRepository, never()).save(any());
    }
}
