<script setup>
  import { ref } from 'vue'
  import { login, saveSession } from '../api'

  const emit = defineEmits(['logged-in'])

  const username = ref('')
  const password = ref('')
  const loading = ref(false)
  const error = ref('')

  async function submit () {
    if (!username.value.trim() || !password.value) {
      error.value = 'Saisissez votre identifiant et votre mot de passe.'
      return
    }
    loading.value = true
    error.value = ''
    try {
      const session = await login(username.value.trim(), password.value)
      saveSession(session)
      emit('logged-in', session.username)
    } catch (e) {
      // 401 : identifiants refusés. Sinon, l'API est indisponible : ne pas accuser l'utilisateur.
      error.value = e.status === 401
        ? 'Identifiants invalides.'
        : 'Connexion impossible pour le moment. Réessayez plus tard.'
      password.value = ''
    } finally {
      loading.value = false
    }
  }
</script>

<template>
  <v-container max-width="420">
    <v-card class="pa-4">
      <v-card-title>Connexion</v-card-title>
      <v-text-field v-model="username" autocomplete="username" label="Identifiant" />
      <v-text-field
        v-model="password"
        autocomplete="current-password"
        label="Mot de passe"
        type="password"
        @keyup.enter="submit"
      />
      <v-alert v-if="error" class="mb-4" type="error">{{ error }}</v-alert>
      <v-btn block color="primary" :loading="loading" @click="submit">Se connecter</v-btn>
    </v-card>
  </v-container>
</template>
