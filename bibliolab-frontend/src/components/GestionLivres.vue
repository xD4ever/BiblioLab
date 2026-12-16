<script setup>
  import { computed, onMounted, ref, watch } from 'vue'
  import { apiFetch, errorMessage } from '../api'
  import { useLivresPagines } from '../composables/useLivresPagines'
  import DialogueFormulaireLivre from './DialogueFormulaireLivre.vue'

  // isAdmin : seul le rôle ADMIN voit « Modifier » et « Supprimer » ; un lecteur (USER) peut seulement ajouter.
  defineProps({
    isAdmin: { type: Boolean, default: false },
  })
  // Filtre par thème, partagé avec l'écran Thèmes (« Voir les livres »).
  const themeId = defineModel('themeId', { type: Number, default: null })

  const authors = ref([])
  const themes = ref([])
  const actionError = ref('')
  const titleFilter = ref('')
  const dialogOpen = ref(false)
  const editedBook = ref(null)

  // Livres chargés page par page ; le thème et le texte sont filtrés par l'API, sur tout le catalogue.
  const {
    books, page, totalPages, totalElements, loading, error,
    load: loadBooks, reloadFromFirstPage, reloadAfterDelete, onSearchInput,
  } = useLivresPagines(() => ({ themeId: themeId.value, search: titleFilter.value }))

  const themeOptions = computed(() => [
    { title: 'Tous', value: null },
    ...themes.value.map(theme => ({ title: theme.name, value: theme.id })),
  ])

  // Auteurs et thèmes alimentent le filtre et les listes du formulaire.
  async function loadReferences () {
    try {
      [authors.value, themes.value] = await Promise.all([apiFetch('/authors'), apiFetch('/themes')])
    } catch (e) {
      actionError.value = errorMessage(e)
    }
  }

  function openDialog (book = null) {
    editedBook.value = book
    dialogOpen.value = true
  }

  async function remove (book) {
    if (!window.confirm(`Supprimer « ${book.title} » ?`)) return
    actionError.value = ''
    try {
      await apiFetch(`/books/${book.id}`, { method: 'DELETE' })
      reloadAfterDelete()
    } catch (e) {
      actionError.value = errorMessage(e)
    }
  }

  watch(themeId, reloadFromFirstPage)
  watch(titleFilter, onSearchInput)
  onMounted(() => Promise.all([loadBooks(), loadReferences()]))
</script>

<template>
  <section>
    <div class="d-flex align-center justify-space-between mb-5">
      <h1 class="page-title">Gestion des Ouvrages</h1>
      <v-btn color="primary" flat prepend-icon="mdi-plus" @click="openDialog()">Ajouter un livre</v-btn>
    </div>

    <div class="d-flex flex-wrap align-center ga-3 mb-4">
      <v-text-field
        v-model="titleFilter"
        class="filter-title"
        clearable
        density="compact"
        hide-details
        placeholder="Filtrer par titre ou auteur..."
        variant="outlined"
      />
      <v-select
        v-model="themeId"
        class="filter-theme"
        density="compact"
        hide-details
        :items="themeOptions"
        variant="outlined"
      >
        <template #selection="{ item }">Thème : {{ item.title }}</template>
      </v-select>
      <v-chip label variant="tonal">
        {{ totalElements }} résultat{{ totalElements > 1 ? 's' : '' }}
      </v-chip>
    </div>

    <v-alert
      v-if="actionError"
      class="mb-4"
      closable
      density="compact"
      type="error"
      variant="tonal"
      @click:close="actionError = ''"
    >
      {{ actionError }}
    </v-alert>

    <v-progress-linear v-if="loading" class="mb-3" color="primary" indeterminate />
    <v-alert v-if="error" density="compact" type="error" variant="tonal">{{ error }}</v-alert>
    <v-alert v-else-if="!loading && totalElements === 0" density="compact" type="info" variant="tonal">
      Aucun livre ne correspond à ces filtres.
    </v-alert>
    <div v-else-if="books.length > 0" class="d-flex flex-column ga-3">
      <v-card
        v-for="book in books"
        :key="book.id"
        class="d-flex align-center flex-wrap ga-3 pa-4"
        rounded="lg"
        variant="outlined"
      >
        <div class="flex-grow-1">
          <div class="book-title">{{ book.title }}</div>
          <div class="d-flex align-center flex-wrap ga-3 mt-1">
            <span class="book-meta">{{ book.authorName }} · Année : {{ book.publicationYear }}</span>
            <v-chip color="primary" size="small" variant="tonal">{{ book.themeName }}</v-chip>
          </div>
        </div>
        <template v-if="isAdmin">
          <v-btn size="small" variant="tonal" @click="openDialog(book)">Modifier</v-btn>
          <v-btn color="error" size="small" variant="outlined" @click="remove(book)">Supprimer</v-btn>
        </template>
      </v-card>

      <v-pagination
        v-if="totalPages > 1"
        v-model="page"
        class="mt-2"
        density="comfortable"
        :disabled="loading"
        :length="totalPages"
        total-visible="7"
      />
    </div>

    <DialogueFormulaireLivre
      v-model="dialogOpen"
      :authors="authors"
      :book="editedBook"
      :themes="themes"
      @saved="loadBooks"
    />
  </section>
</template>

<style scoped>
  .page-title {
    font-size: 1.375rem;
    font-weight: 500;
  }

  .filter-title {
    flex: 1 1 260px;
  }

  .filter-theme {
    flex: 0 1 220px;
  }

  .book-title {
    font-size: 1.05rem;
  }

  .book-meta {
    color: rgba(var(--v-theme-on-surface), 0.7);
    font-size: 0.875rem;
  }
</style>
