<script setup>
  import { onMounted, onUnmounted, ref } from 'vue'
  import BookList from './components/BookList.vue'
  import LoginForm from './components/LoginForm.vue'
  import { clearSession, getUser, hasExpiredSession, SESSION_EXPIRED_EVENT, tokenExpiresInMs } from './api'

  const EXPIRED_MESSAGE = 'Votre session a expiré, reconnectez-vous.'

  // Un token expiré trouvé au chargement de la page : on prévient avant de l'effacer.
  const sessionMessage = ref(hasExpiredSession() ? EXPIRED_MESSAGE : '')
  const user = ref(getUser())
  let expiryTimer = null

  /** Déconnecte l'utilisateur quand son token arrive à expiration, même sans appel à l'API. */
  function watchExpiry () {
    clearTimeout(expiryTimer)
    if (user.value) {
      expiryTimer = setTimeout(onSessionExpired, tokenExpiresInMs())
    }
  }

  function onSessionExpired () {
    clearSession()
    user.value = null
    sessionMessage.value = EXPIRED_MESSAGE
  }

  function onLoggedIn (username) {
    user.value = username
    sessionMessage.value = ''
    watchExpiry()
  }

  function logout () {
    clearSession()
    user.value = null
    watchExpiry()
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
    <v-app-bar title="BiblioLab">
      <template v-if="user" #append>
        <span class="mr-4">Connecté : {{ user }}</span>
        <v-btn @click="logout">Se déconnecter</v-btn>
      </template>
    </v-app-bar>
    <v-main>
      <v-container v-if="sessionMessage" max-width="420">
        <v-alert closable type="warning" @click:close="sessionMessage = ''">{{ sessionMessage }}</v-alert>
      </v-container>
      <LoginForm v-if="!user" @logged-in="onLoggedIn" />
      <BookList />
    </v-main>
  </v-app>
</template>
