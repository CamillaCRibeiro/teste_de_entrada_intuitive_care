import { ref } from 'vue'
import { obterEstatisticas } from '../api/estatisticas.js'
import { ApiError } from '../api/client.js'

export function useEstatisticas() {
  const estatisticas = ref(null)
  const loading = ref(false)
  const error = ref(null)

  async function fetchEstatisticas() {
    loading.value = true
    error.value = null
    try {
      estatisticas.value = await obterEstatisticas()
    } catch (err) {
      estatisticas.value = null
      error.value = err instanceof ApiError ? err.message : 'Erro inesperado.'
    } finally {
      loading.value = false
    }
  }

  return { estatisticas, loading, error, fetchEstatisticas }
}
