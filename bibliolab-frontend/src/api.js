// Appels HTTP vers l'API, centralisés : l'URL de l'API et le token ne sont écrits qu'ici.

// http://localhost:8080/api par défaut ; modifiable dans .env.local (VITE_API_URL), fichier ignoré par Git.
const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'
const TOKEN_KEY = 'bibliolab_token'
const USER_KEY = 'bibliolab_user'
const ROLE_KEY = 'bibliolab_role'

/** Événement émis quand l'API refuse le token (401) : l'interface invite à se reconnecter. */
export const SESSION_EXPIRED_EVENT = 'bibliolab:session-expired'

// Le contenu d'un JWT (2e partie) est du JSON encodé en base64url, lisible sans le secret.
function readTokenPayload (token) {
  try {
    const base64 = token.split('.')[1].replaceAll('-', '+').replaceAll('_', '/')
    return JSON.parse(atob(base64))
  } catch {
    return null
  }
}

/** Millisecondes avant l'expiration du token enregistré (0 si absent, illisible ou déjà expiré). */
export function tokenExpiresInMs () {
  const token = localStorage.getItem(TOKEN_KEY)
  const payload = token ? readTokenPayload(token) : null
  if (!payload?.exp) return 0
  return Math.max(0, payload.exp * 1000 - Date.now())
}

/** Vrai si un token est enregistré mais expiré : il faut se reconnecter. */
export function hasExpiredSession () {
  return localStorage.getItem(TOKEN_KEY) !== null && tokenExpiresInMs() === 0
}

/** Nom de l'utilisateur connecté, ou null. Un token expiré est effacé. */
export function getUser () {
  if (localStorage.getItem(TOKEN_KEY) === null) return null
  if (tokenExpiresInMs() === 0) {
    clearSession()
    return null
  }
  return localStorage.getItem(USER_KEY)
}

/**
 * Rôle de l'utilisateur connecté (« ADMIN » ou « USER »), ou null.
 * Sert seulement à adapter l'interface : c'est l'API qui applique réellement les droits.
 */
export function getRole () {
  return getUser() === null ? null : localStorage.getItem(ROLE_KEY)
}

export function saveSession (session) {
  localStorage.setItem(TOKEN_KEY, session.token)
  localStorage.setItem(USER_KEY, session.username)
  localStorage.setItem(ROLE_KEY, session.role)
}

export function clearSession () {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
  localStorage.removeItem(ROLE_KEY)
}

/** Message à afficher pour une erreur levée par apiFetch. */
export function errorMessage (error) {
  if (error.status === 0) return 'API indisponible : impossible de joindre le serveur.'
  if (error.status === 403) return 'Action réservée au rôle ADMIN.'
  return error.message
}

/**
 * Appelle l'API ; ajoute « Authorization: Bearer <token> » si l'utilisateur est connecté.
 * En cas d'erreur, lève une Error dont « status » vaut le code HTTP (0 si l'API est injoignable)
 * et dont le message est celui renvoyé par l'API quand il existe.
 */
export async function apiFetch (path, options = {}) {
  const headers = { ...options.headers }
  if (options.body) headers['Content-Type'] = 'application/json'
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) headers.Authorization = `Bearer ${token}`

  let response
  try {
    response = await fetch(`${API_URL}${path}`, { ...options, headers })
  } catch {
    throw Object.assign(new Error('API injoignable'), { status: 0 })
  }

  if (response.status === 401 && token) {
    clearSession()
    window.dispatchEvent(new Event(SESSION_EXPIRED_EVENT))
  }
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw Object.assign(new Error(body?.message ?? `HTTP ${response.status}`), { status: response.status })
  }
  return response.status === 204 ? null : response.json()
}

export function login (username, password) {
  return apiFetch('/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password }),
  })
}
