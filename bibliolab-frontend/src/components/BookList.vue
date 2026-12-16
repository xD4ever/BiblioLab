<script setup>
// Première version : un tableau local, au format du contrat JSON de GET /api/books.
// Il sera remplacé par l'appel à l'API (LIB-06).
const books = [
  {
    id: 1,
    title: 'Dune',
    publicationYear: 1965,
    authorId: 1,
    authorName: 'Frank Herbert',
    themeId: 1,
    themeName: 'Science-fiction',
  },
  {
    id: 2,
    title: 'Fondation',
    publicationYear: 1951,
    authorId: 2,
    authorName: 'Isaac Asimov',
    themeId: 1,
    themeName: 'Science-fiction',
  },
]
</script>

<template>
  <v-container>
    <h1>Catalogue BiblioLab</h1>
    <v-row>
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
