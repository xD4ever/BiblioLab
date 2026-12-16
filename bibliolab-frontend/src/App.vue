<script setup>
  import { onMounted, onUnmounted, ref } from 'vue'
  import PageAuteurs from './components/PageAuteurs.vue'
  import ListeLivres from './components/ListeLivres.vue'
  import GestionLivres from './components/GestionLivres.vue'
  import FormulaireConnexion from './components/FormulaireConnexion.vue'
  import PageThemes from './components/PageThemes.vue'
  import { clearSession, getRole, getUser, hasExpiredSession, SESSION_EXPIRED_EVENT, tokenExpiresInMs } from './api'

  const EXPIRED_MESSAGE = 'Votre session a expiré, reconnectez-vous.'

  // Un token expiré trouvé au chargement de la page : on prévient avant de l'effacer.
  const sessionMessage = ref(hasExpiredSession() ? EXPIRED_MESSAGE : '')
  const user = ref(getUser())
  const role = ref(getRole())
  // Écran affiché une fois connecté : 'books', 'authors' ou 'themes'.
  const page = ref('books')
  // Filtre par thème de l'écran Livres, posé par « Voir les livres » depuis l'écran Thèmes.
  const themeFilter = ref(null)
  let expiryTimer = null

  /** Déconnecte l'utilisateur quand son token arrive à expiration, même sans appel à l'API. */
  function watchExpiry () {
    clearTimeout(expiryTimer)
    if (user.value) {
      expiryTimer = setTimeout(onSessionExpired, tokenExpiresInMs())
    }
  }

  function resetSession () {
    clearSession()
    user.value = null
    role.value = null
    page.value = 'books'
    themeFilter.value = null
  }

  function onSessionExpired () {
    resetSession()
    sessionMessage.value = EXPIRED_MESSAGE
  }

  function onLoggedIn (session) {
    user.value = session.username
    role.value = session.role
    sessionMessage.value = ''
    watchExpiry()
  }

  function logout () {
    resetSession()
    watchExpiry()
  }

  function showThemeBooks (themeId) {
    themeFilter.value = themeId
    page.value = 'books'
  }

  onMounted(() => {
    window.addEventListener(SESSION_EXPIRED_EVENT, onSessionExpired)
    watchExpiry()
  })

  onUnmounted(() => {
    window.removeEventListener(SESSION_EXPIRED_EVENT, onSessionExpired)
    clearTimeout(expiryTimer)
  })
</script>

<template>
  <v-app>
    <v-app-bar border="b" color="surface" flat height="64">
      <div class="brand">
        <span class="brand-logo">B</span>
        <span class="brand-name">BiblioLab</span>
      </div>

      <v-tabs
        v-if="user"
        v-model="page"
        class="ml-6"
        color="primary"
        height="64"
      >
        <v-tab value="books">Livres</v-tab>
        <v-tab value="authors">Auteurs</v-tab>
        <v-tab value="themes">Thèmes</v-tab>
      </v-tabs>

      <v-spacer />

      <template v-if="user">
        <v-chip class="mr-2" color="success" size="small" variant="tonal">Connecté : {{ user }}</v-chip>
        <v-btn class="mr-6" size="small" variant="outlined" @click="logout">Se déconnecter</v-btn>
      </template>
      <v-chip v-else class="mr-6" size="small" variant="outlined">Visiteur (Public)</v-chip>
    </v-app-bar>

    <v-main>
      <!-- 01 : visiteur — connexion + catalogue public -->
      <v-container v-if="!user" class="py-6" max-width="720">
        <FormulaireConnexion @logged-in="onLoggedIn" />
        <v-alert
          v-if="sessionMessage"
          border="start"
          class="mt-4"
          closable
          density="compact"
          type="warning"
          variant="tonal"
          @click:close="sessionMessage = ''"
        >
          Jeton expiré : « {{ sessionMessage }} »
        </v-alert>
        <ListeLivres class="mt-6" />
      </v-container>

      <!-- 02 à 05 : connecté — gestion des livres, auteurs et thèmes -->
      <v-container v-else class="py-6" max-width="1100">
        <GestionLivres v-if="page === 'books'" v-model:theme-id="themeFilter" :is-admin="role === 'ADMIN'" />
        <PageAuteurs v-else-if="page === 'authors'" />
        <PageThemes v-else @show-books="showThemeBooks" />
      </v-container>
    </v-main>
  </v-app>
</template>

<style scoped>
  .brand {
    align-items: center;
    display: flex;
    gap: 10px;
    margin-left: 24px;
  }

  .brand-logo {
    align-items: center;
    background: rgb(var(--v-theme-primary));
    border-radius: 6px;
    color: #fff;
    display: inline-flex;
    font-size: 0.875rem;
    font-weight: 500;
    height: 28px;
    justify-content: center;
    width: 28px;
  }

  .brand-name {
    font-size: 1.15rem;
  }
</style>
