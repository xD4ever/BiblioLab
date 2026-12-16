<script setup>
  import { onMounted, ref } from 'vue'
  import { apiFetch, errorMessage } from '../api'

  const authors = ref([])
  const bookCounts = ref({})
  const loading = ref(true)
  const error = ref('')
  const name = ref('')
  const saving = ref(false)
  const formError = ref('')

  async function load () {
    loading.value = true
    error.value = ''
    try {
      const [authorList, books] = await Promise.all([apiFetch('/authors'), apiFetch('/books')])
      authors.value = authorList
      // « Ouvrages liés » : l'API n'a pas de compteur, on compte les livres déjà chargés.
      bookCounts.value = books.reduce((counts, book) => {
        counts[book.authorId] = (counts[book.authorId] ?? 0) + 1
        return counts
      }, {})
    } catch (e) {
      error.value = errorMessage(e)
    } finally {
      loading.value = false
    }
  }

  async function create () {
    if (!name.value.trim()) {
      formError.value = 'Le nom est obligatoire.'
      return
    }
    saving.value = true
    formError.value = ''
    try {
      await apiFetch('/authors', { method: 'POST', body: JSON.stringify({ name: name.value.trim() }) })
      name.value = ''
      await load()
    } catch (e) {
      formError.value = errorMessage(e)
    } finally {
      saving.value = false
    }
  }

  const plural = count => `${count} livre${count > 1 ? 's' : ''}`

  onMounted(load)
</script>

<template>
  <v-row>
    <v-col cols="12" md="7">
      <h1 class="page-title mb-4">Liste des Auteurs</h1>

      <v-progress-linear v-if="loading" color="primary" indeterminate />
      <v-alert v-else-if="error" density="compact" type="error" variant="tonal">{{ error }}</v-alert>
      <v-table v-else class="ref-table">
        <thead>
          <tr>
            <th class="col-id">ID</th>
            <th>Nom complet de l'auteur</th>
            <th class="col-side">Ouvrages liés</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="author in authors" :key="author.id">
            <td class="col-id">#{{ author.id }}</td>
            <td class="name">{{ author.name }}</td>
            <td class="col-side">
              <v-chip size="x-small" variant="tonal">{{ plural(bookCounts[author.id] ?? 0) }}</v-chip>
            </td>
          </tr>
          <tr v-if="authors.length === 0">
            <td class="text-medium-emphasis" colspan="3">Aucun auteur pour le moment.</td>
          </tr>
        </tbody>
      </v-table>
    </v-col>

    <v-col cols="12" md="5">
      <v-card class="pa-5" color="surface-light" rounded="lg" variant="outlined">
        <h2 class="card-title mb-4">Nouvel Auteur</h2>
        <v-form @submit.prevent="create">
          <label class="field-label" for="author-name">Nom de l'auteur *</label>
          <v-text-field
            id="author-name"
            v-model="name"
            bg-color="surface"
            counter="100"
            density="compact"
            :error="!!formError"
            maxlength="100"
            placeholder="Ex : Ursula K. Le Guin"
            variant="outlined"
          />
          <v-btn
            block
            color="primary"
            flat
            :loading="saving"
            type="submit"
          >
            Ajouter l'auteur
          </v-btn>
        </v-form>
        <v-alert
          v-if="formError"
          class="mt-4"
          density="compact"
          type="error"
          variant="tonal"
        >
          {{ formError }}
        </v-alert>
        <p class="endpoint mt-4">Validation : @NotBlank, max 100 caractères.</p>
      </v-card>
    </v-col>
  </v-row>
</template>

<style scoped>
  .page-title {
    font-size: 1.375rem;
    font-weight: 500;
  }

  .card-title {
    font-size: 1.05rem;
    font-weight: 500;
  }

  .endpoint {
    color: rgba(var(--v-theme-on-surface), 0.6);
    font-size: 0.8rem;
  }

  .field-label {
    display: block;
    font-size: 0.875rem;
    margin-bottom: 6px;
  }

  .ref-table thead th {
    background: rgb(var(--v-theme-surface-light));
    font-size: 0.8rem;
  }

  .col-id {
    width: 70px;
  }

  .col-side {
    width: 140px;
  }

  .name {
    font-size: 1rem;
  }
</style>
