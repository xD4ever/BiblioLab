<script setup>
  import { onMounted, ref, watch } from 'vue'
  import { useLivresPagines } from '../composables/useLivresPagines'

  const search = ref('')

  // Le catalogue est chargé page par page : la recherche (titre ou auteur) est faite par l'API,
  // sur tous les livres, et pas seulement sur la page affichée.
  const { books, page, totalPages, totalElements, loading, error, appliedSearch, load, onSearchInput }
    = useLivresPagines(() => ({ search: search.value }))

  watch(search, onSearchInput)
  onMounted(load)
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

    <v-progress-linear v-if="loading" class="mb-3" color="primary" indeterminate />
    <v-alert
      v-if="error"
      border="start"
      density="compact"
      type="error"
      variant="tonal"
    >
      API indisponible : « {{ error }} »
    </v-alert>
    <template v-else-if="!loading && totalElements === 0">
      <p v-if="appliedSearch" class="text-medium-emphasis">
        Aucun livre ne correspond à « {{ appliedSearch }} ».
      </p>
      <v-alert
        v-else
        border="start"
        density="compact"
        type="info"
        variant="tonal"
      >
        Catalogue vide : « Aucun livre n'est disponible pour le moment. »
      </v-alert>
    </template>
    <template v-else-if="books.length > 0">
      <v-row>
        <v-col v-for="book in books" :key="book.id" cols="12" sm="6">
          <v-card class="pa-4" height="100%" rounded="lg" variant="outlined">
            <div class="book-title">{{ book.title }}</div>
            <div class="book-meta">{{ book.authorName }} · {{ book.publicationYear }}</div>
            <v-chip class="mt-3" color="primary" size="small" variant="tonal">{{ book.themeName }}</v-chip>
          </v-card>
        </v-col>
      </v-row>

      <div class="d-flex align-center justify-space-between flex-wrap ga-3 mt-4">
        <span class="book-meta">
          {{ totalElements }} livre{{ totalElements > 1 ? 's' : '' }} · page {{ page }} sur {{ totalPages }}
        </span>
        <v-pagination
          v-if="totalPages > 1"
          v-model="page"
          density="comfortable"
          :disabled="loading"
          :length="totalPages"
          total-visible="7"
        />
      </div>
    </template>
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
