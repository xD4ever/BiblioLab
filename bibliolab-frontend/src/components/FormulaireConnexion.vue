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
      emit('logged-in', session)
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
  <section class="login-box">
    <h2 class="box-title mb-3">Connexion Espace Gestion</h2>
    <v-form @submit.prevent="submit">
      <v-row dense>
        <v-col cols="12" sm="6">
          <v-text-field
            v-model="username"
            autocomplete="username"
            density="compact"
            hide-details
            placeholder="Identifiant (ex: admin / reader)"
            variant="outlined"
          />
        </v-col>
        <v-col cols="12" sm="6">
          <v-text-field
            v-model="password"
            autocomplete="current-password"
            density="compact"
            hide-details
            placeholder="Mot de passe"
            type="password"
            variant="outlined"
          />
        </v-col>
      </v-row>
      <v-btn
        block
        class="mt-3"
        color="primary"
        flat
        :loading="loading"
        type="submit"
      >
        Se connecter
      </v-btn>
    </v-form>
    <v-alert
      v-if="error"
      class="mt-3"
      density="compact"
      type="error"
      variant="tonal"
    >
      {{ error }}
    </v-alert>
  </section>
</template>

<style scoped>
  .login-box {
    border: 2px dashed rgba(var(--v-theme-primary), 0.35);
    border-radius: 8px;
    padding: 16px 20px;
  }

  .box-title {
    font-size: 1rem;
    font-weight: 500;
  }
</style>
