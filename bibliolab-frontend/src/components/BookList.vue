<script setup>
  import { computed, onMounted, ref } from 'vue'
  import { apiFetch } from '../api'

  const books = ref([])
  const loading = ref(true)
  const error = ref('')
  const search = ref('')

  // Recherche locale sur le titre et l'auteur : le catalogue est déjà chargé en entier.
  const visibleBooks = computed(() => {
    const query = (search.value ?? '').trim().toLowerCase()
    if (!query) return books.value
    return books.value.filter(book =>
      book.title.toLowerCase().includes(query) || book.authorName.toLowerCase().includes(query))
  })

  // Chargement une seule fois, à l'ouverture de la page.
  // L'utilitaire commun gère l'URL de l'API et le token.
  onMounted(async () => {
    try {
      books.value = await apiFetch('/books')
    } catch {
      error.value = 'Impossible de charger le catalogue.'
    } finally {
      loading.value = false
    }
  })
</script>

<template>
  <section>
    <div class="d-flex align-center justify-space-between flex-wrap ga-3 mb-4">
      <h1 class="page-title">Catalogue BiblioLab</h1>
      <v-text-field
        v-model="search"
        class="search"
        clearable
        density="compact"
        hide-details
        placeholder="Rechercher titre, auteur..."
        variant="outlined"
      />
    </div>

    <v-progress-linear v-if="loading" color="primary" indeterminate />
    <v-alert
      v-else-if="error"
      border="start"
      density="compact"
      type="error"
      variant="tonal"
    >
      API indisponible : « {{ error }} »
    </v-alert>
    <v-alert
      v-else-if="books.length === 0"
      border="start"
      density="compact"
      type="info"
      variant="tonal"
    >
      Catalogue vide : « Aucun livre n'est disponible pour le moment. »
    </v-alert>
    <p v-else-if="visibleBooks.length === 0" class="text-medium-emphasis">
      Aucun livre ne correspond à « {{ search }} ».
    </p>
    <v-row v-else>
      <v-col v-for="book in visibleBooks" :key="book.id" cols="12" sm="6">
        <v-card class="pa-4" height="100%" rounded="lg" variant="outlined">
          <div class="book-title">{{ book.title }}</div>
          <div class="book-meta">{{ book.authorName }} · {{ book.publicationYear }}</div>
          <v-chip class="mt-3" color="primary" size="small" variant="tonal">{{ book.themeName }}</v-chip>
        </v-card>
      </v-col>
    </v-row>
  </section>
</template>

<style scoped>
  .page-title {
    font-size: 1.375rem;
    font-weight: 500;
  }

  .search {
    max-width: 260px;
  }

  .book-title {
    font-size: 1.05rem;
  }

  .book-meta {
    color: rgba(var(--v-theme-on-surface), 0.7);
    font-size: 0.875rem;
  }
</style>
