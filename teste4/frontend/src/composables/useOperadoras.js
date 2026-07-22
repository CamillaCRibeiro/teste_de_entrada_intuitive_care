import { ref } from 'vue'
import { listarOperadoras, obterOperadora, obterDespesas } from '../api/operadoras.js'
import { ApiError } from '../api/client.js'

export function useOperadoras() {
  const data = ref([])
  const operadora = ref(null)
  const despesas = ref([])
  const page = ref(1)
  const limit = ref(20)
  const total = ref(0)
  const total_pages = ref(0)
  const busca = ref('')
  const loading = ref(false)
  const error = ref(null)
  const despesasLoading = ref(false)
  const despesasError = ref(null)

  let debounceTimer = null

  async function fetchListagem() {
    loading.value = true
    error.value = null
    const hadData = data.value.length > 0
    try {
      const result = await listarOperadoras({
        page: page.value,
        limit: limit.value,
        busca: busca.value,
      })
      data.value = result.data
      total.value = result.total
      total_pages.value = result.total_pages
    } catch (err) {
      if (!hadData) {
        data.value = []
      }
      error.value = err instanceof ApiError ? err.message : 'Erro inesperado.'
    } finally {
      loading.value = false
    }
  }

  async function fetchDetalhe(cnpj) {
    loading.value = true
    error.value = null
    operadora.value = null
    try {
      operadora.value = await obterOperadora(cnpj)
    } catch (err) {
      error.value = err instanceof ApiError ? err.message : 'Erro inesperado.'
    } finally {
      loading.value = false
    }
  }

  async function fetchDespesas(cnpj) {
    despesasLoading.value = true
    despesasError.value = null
    despesas.value = []
    try {
      const result = await obterDespesas(cnpj)
      despesas.value = result.despesas
    } catch (err) {
      despesasError.value = err instanceof ApiError ? err.message : 'Erro inesperado.'
    } finally {
      despesasLoading.value = false
    }
  }

  function setPage(newPage) {
    page.value = newPage
    return fetchListagem()
  }

  function setBusca(termo) {
    busca.value = termo
    page.value = 1
    clearTimeout(debounceTimer)
    debounceTimer = setTimeout(() => fetchListagem(), 300)
  }

  return {
    data,
    operadora,
    despesas,
    page,
    limit,
    total,
    total_pages,
    busca,
    loading,
    error,
    despesasLoading,
    despesasError,
    fetchListagem,
    fetchDetalhe,
    fetchDespesas,
    setPage,
    setBusca,
  }
}
