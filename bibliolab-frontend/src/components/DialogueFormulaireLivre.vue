<script setup>
  import { computed, ref, watch } from 'vue'
  import { apiFetch, errorMessage } from '../api'

  // book : le livre à modifier, ou null pour en créer un.
  const props = defineProps({
    book: { type: Object, default: null },
    authors: { type: Array, required: true },
    themes: { type: Array, required: true },
  })
  const open = defineModel({ type: Boolean, default: false })
  const emit = defineEmits(['saved'])

  const form = ref(null)
  const title = ref('')
  const year = ref('')
  const authorId = ref(null)
  const themeId = ref(null)
  const saving = ref(false)
  const error = ref('')

  const required = value => (value !== null && value !== '' && value !== undefined) || 'Champ obligatoire'
  const maxLength = value => (value ?? '').length <= 100 || '100 caractères maximum'

  // Année facultative : chiffres uniquement (ni point, ni virgule), entre 1 et l'année en cours.
  // L'API applique les mêmes règles ; ici, elles évitent un aller-retour et guident la saisie.
  const currentYear = new Date().getFullYear()
  const isEmpty = value => value === '' || value === null || value === undefined
  const digitsOnly = value => isEmpty(value) || /^\d+$/.test(String(value)) || 'Chiffres uniquement, sans point ni virgule'
  const yearRange = value => isEmpty(value) || !/^\d+$/.test(String(value))
    || (Number(value) >= 1 && Number(value) <= currentYear) || `L'année doit être comprise entre 1 et ${currentYear}`

  // Bloque la frappe de tout caractère qui n'est pas un chiffre (« . », « , », « e », « - »…) ;
  // les touches de contrôle (effacer, flèches, Tab, raccourcis Ctrl/Cmd) restent utilisables.
  function digitsOnlyKeydown (event) {
    if (event.ctrlKey || event.metaKey || event.altKey || event.key.length !== 1) return
    if (!/\d/.test(event.key)) event.preventDefault()
  }

  // Les listes affichent le nom ; l'id reste la valeur envoyée à l'API.
  const toItem = item => ({ title: item.name, value: item.id })
  const authorItems = computed(() => props.authors.map(toItem))
  const themeItems = computed(() => props.themes.map(toItem))

  // Exactement le corps envoyé à l'API (contrat LivreRequest).
  const payload = computed(() => ({
    title: title.value.trim(),
    publicationYear: isEmpty(year.value) ? null : Number(year.value),
    authorId: authorId.value,
    themeId: themeId.value,
  }))

  // Pré-remplit le formulaire à chaque ouverture.
  watch(open, isOpen => {
    if (!isOpen) return
    title.value = props.book?.title ?? ''
    year.value = props.book?.publicationYear ?? ''
    authorId.value = props.book?.authorId ?? null
    themeId.value = props.book?.themeId ?? null
    error.value = ''
  })

  async function save () {
    const { valid } = await form.value.validate()
    if (!valid) return
    saving.value = true
    error.value = ''
    try {
      await (props.book
        ? apiFetch(`/books/${props.book.id}`, { method: 'PUT', body: JSON.stringify(payload.value) })
        : apiFetch('/books', { method: 'POST', body: JSON.stringify(payload.value) }))
      open.value = false
      emit('saved')
    } catch (e) {
      error.value = errorMessage(e)
    } finally {
      saving.value = false
    }
  }
</script>

<template>
  <v-dialog v-model="open" max-width="620" persistent>
    <v-card rounded="lg">
      <div class="d-flex align-center justify-space-between px-6 pt-5 pb-3">
        <h2 class="dialog-title">{{ book ? 'Modifier un livre' : 'Ajouter un livre' }}</h2>
        <v-btn
          aria-label="Fermer"
          icon="mdi-close"
          size="small"
          variant="text"
          @click="open = false"
        />
      </div>
      <v-divider />

      <v-form ref="form" class="px-6 pt-5" @submit.prevent="save">
        <label class="field-label" for="book-title">Titre de l'ouvrage *</label>
        <v-text-field
          id="book-title"
          v-model="title"
          counter="100"
          density="compact"
          :rules="[required, maxLength]"
          variant="outlined"
        />

        <label class="field-label" for="book-year">Année de publication</label>
        <v-text-field
          id="book-year"
          v-model="year"
          density="compact"
          inputmode="numeric"
          maxlength="4"
          :placeholder="`1 à ${currentYear}`"
          :rules="[digitsOnly, yearRange]"
          variant="outlined"
          @keydown="digitsOnlyKeydown"
        />

        <label class="field-label" for="book-author">Auteur *</label>
        <v-select
          id="book-author"
          v-model="authorId"
          density="compact"
          :items="authorItems"
          :rules="[required]"
          variant="outlined"
        />

        <label class="field-label" for="book-theme">Thème *</label>
        <v-select
          id="book-theme"
          v-model="themeId"
          density="compact"
          :items="themeItems"
          :rules="[required]"
          variant="outlined"
        />

        <v-alert
          v-if="error"
          class="mt-4"
          density="compact"
          type="error"
          variant="tonal"
        >
          {{ error }}
        </v-alert>
      </v-form>

      <v-divider class="mt-5" />
      <v-card-actions class="px-6 py-4">
        <v-spacer />
        <v-btn variant="outlined" @click="open = false">Annuler</v-btn>
        <v-btn
          color="primary"
          :loading="saving"
          variant="flat"
          @click="save"
        >
          Enregistrer
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<style scoped>
  .dialog-title {
    font-size: 1.25rem;
    font-weight: 500;
  }

  .field-label {
    display: block;
    font-size: 0.875rem;
    margin-bottom: 6px;
  }
</style>
