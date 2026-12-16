<script setup>
  import { onMounted, ref } from 'vue'
  import { apiFetch } from '../api'

  const books = ref([])
  const loading = ref(true)
  const error = ref('')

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
  <v-container>
    <h1>Catalogue BiblioLab</h1>
    <v-progress-linear v-if="loading" indeterminate />
    <v-alert v-else-if="error" type="error">{{ error }}</v-alert>
    <v-alert v-else-if="books.length === 0" type="info">Aucun livre n'est disponible pour le moment.</v-alert>
    <v-row v-else>
      <v-col v-for="book in books" :key="book.id" cols="12" md="6">
        <v-card>
          <v-card-title>{{ book.title }}</v-card-title>
          <v-card-text>
            {{ book.authorName }} · {{ book.publicationYear }}
            <br>Thème : {{ book.themeName }}
          </v-card-text>
        </v-card>
      </v-col>
    </v-row>
  </v-container>
</template>
