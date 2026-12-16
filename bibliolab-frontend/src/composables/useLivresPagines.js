import { onBeforeUnmount, ref, watch } from 'vue'
import { apiFetch } from '../api'

/** Nombre de livres affichés par page (l'API en accepte au plus 50). */
export const PAGE_SIZE = 10

/** Délai avant d'interroger l'API pendant la saisie d'une recherche (une requête par pause, pas par touche). */
export const SEARCH_DELAY_MS = 300

/**
 * Liste des livres chargée page par page depuis GET /api/books.
 * filters : fonction qui renvoie les filtres courants, { themeId, search } (tous deux facultatifs).
 * page compte à partir de 1, comme v-pagination ; l'API compte à partir de 0.
 */
export function useLivresPagines (filters) {
  const books = ref([])
  const page = ref(1)
  const totalPages = ref(0)
  const totalElements = ref(0)
  const loading = ref(true)
  const error = ref('')
  // Recherche réellement envoyée avec la dernière réponse (le champ, lui, peut déjà avoir changé).
  const appliedSearch = ref('')

  // Plusieurs requêtes peuvent se croiser (saisie rapide, clics sur les pages) : seule la dernière compte.
  let lastRequest = 0

  async function load () {
    const request = ++lastRequest
    const { themeId, search } = filters()
    const params = new URLSearchParams({ page: page.value - 1, size: PAGE_SIZE })
    if (themeId) params.set('themeId', themeId)
    if (search?.trim()) params.set('search', search.trim())

    loading.value = true
    error.value = ''
    try {
      const result = await apiFetch(`/books?${params}`)
      if (request !== lastRequest) return
      books.value = result.content
      totalPages.value = result.page.totalPages
      totalElements.value = result.page.totalElements
      appliedSearch.value = search?.trim() ?? ''
    } catch {
      if (request !== lastRequest) return
      error.value = 'Impossible de charger le catalogue.'
    } finally {
      if (request === lastRequest) loading.value = false
    }
  }

  /** Un filtre a changé : retour à la page 1 (le changement de page déclenche lui-même le chargement). */
  function reloadFromFirstPage () {
    if (page.value === 1) load()
    else page.value = 1
  }

  /** Recharge après une suppression : si la page devient vide, on recule d'une page. */
  function reloadAfterDelete () {
    if (books.value.length === 1 && page.value > 1) page.value--
    else load()
  }

  let searchTimer = null
  /** À appeler quand la recherche change : attend une pause dans la saisie avant de recharger. */
  function onSearchInput () {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(reloadFromFirstPage, SEARCH_DELAY_MS)
  }

  watch(page, load)
  onBeforeUnmount(() => clearTimeout(searchTimer))

  return {
    books,
    page,
    totalPages,
    totalElements,
    loading,
    error,
    appliedSearch,
    load,
    reloadFromFirstPage,
    reloadAfterDelete,
    onSearchInput,
  }
}
