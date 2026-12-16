<script setup>
  import { onMounted, ref } from 'vue'
  import { apiFetch, errorMessage } from '../api'

  const emit = defineEmits(['show-books'])

  const themes = ref([])
  const loading = ref(true)
  const error = ref('')
  const name = ref('')
  const saving = ref(false)
  // { status, message } : le statut HTTP est affiché, comme sur le wireframe (409 = doublon).
  const formError = ref(null)

  async function load () {
    loading.value = true
    error.value = ''
    try {
      themes.value = await apiFetch('/themes')
    } catch (e) {
      error.value = errorMessage(e)
    } finally {
      loading.value = false
    }
  }

  async function create () {
    if (!name.value.trim()) {
      formError.value = { status: null, message: 'Le nom est obligatoire.' }
      return
    }
    saving.value = true
    formError.value = null
    try {
      await apiFetch('/themes', { method: 'POST', body: JSON.stringify({ name: name.value.trim() }) })
      name.value = ''
      await load()
    } catch (e) {
      formError.value = {
        status: e.status || null,
        message: e.status === 409 ? 'Ce thème existe déjà dans la base.' : errorMessage(e),
      }
    } finally {
      saving.value = false
    }
  }

  onMounted(load)
</script>

<template>
  <v-row>
    <v-col cols="12" md="7">
      <h1 class="page-title mb-4">Thèmes Littéraires</h1>

      <v-progress-linear v-if="loading" color="primary" indeterminate />
      <v-alert v-else-if="error" density="compact" type="error" variant="tonal">{{ error }}</v-alert>
      <v-table v-else class="ref-table">
        <thead>
          <tr>
            <th class="col-id">ID</th>
            <th>Libellé du thème</th>
            <th class="col-side">Filtrage</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="theme in themes" :key="theme.id">
            <td class="col-id">#{{ theme.id }}</td>
            <td><v-chip color="primary" size="small" variant="tonal">{{ theme.name }}</v-chip></td>
            <td class="col-side">
              <a class="link" href="#" @click.prevent="emit('show-books', theme.id)">Voir les livres →</a>
            </td>
          </tr>
          <tr v-if="themes.length === 0">
            <td class="text-medium-emphasis" colspan="3">Aucun thème pour le moment.</td>
          </tr>
        </tbody>
      </v-table>
    </v-col>

    <v-col cols="12" md="5">
      <v-card class="pa-5" color="surface-light" rounded="lg" variant="outlined">
        <h2 class="card-title mb-4">Nouveau Thème</h2>
        <v-form @submit.prevent="create">
          <label class="field-label" for="theme-name">Nom du thème *</label>
          <v-text-field
            id="theme-name"
            v-model="name"
            bg-color="surface"
            counter="100"
            density="compact"
            :error="!!formError"
            maxlength="100"
            placeholder="Ex : Fantasy"
            variant="outlined"
          />
          <v-btn
            block
            color="primary"
            flat
            :loading="saving"
            type="submit"
          >
            Ajouter le thème
          </v-btn>
        </v-form>
        <v-alert
          v-if="formError"
          class="mt-4"
          density="compact"
          type="error"
          variant="tonal"
        >
          <div v-if="formError.status === 409">Erreur HTTP 409 (DuplicateResource)</div>
          <div v-else-if="formError.status">Erreur HTTP {{ formError.status }}</div>
          <div>{{ formError.message }}</div>
        </v-alert>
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
    width: 160px;
  }

  .link {
    color: rgb(var(--v-theme-primary));
    font-size: 0.875rem;
    text-decoration: none;
  }
</style>
