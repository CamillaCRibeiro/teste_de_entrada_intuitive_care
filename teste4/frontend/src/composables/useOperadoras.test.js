import { beforeEach, describe, expect, it, vi } from 'vitest'
import { useOperadoras } from './useOperadoras.js'
import { ApiError } from '../api/client.js'

vi.mock('../api/operadoras.js', () => ({
  listarOperadoras: vi.fn(),
  obterOperadora: vi.fn(),
  obterDespesas: vi.fn(),
}))

import { listarOperadoras, obterOperadora, obterDespesas } from '../api/operadoras.js'

describe('useOperadoras', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('fetchListagem popula dados e metadados de paginação', async () => {
    listarOperadoras.mockResolvedValue({
      data: [{ cnpj: '123', razao_social: 'Teste SA' }],
      page: 1,
      limit: 20,
      total: 1,
      total_pages: 1,
    })

    const { data, total, total_pages, loading, error, fetchListagem } = useOperadoras()
    await fetchListagem()

    expect(loading.value).toBe(false)
    expect(error.value).toBeNull()
    expect(data.value).toHaveLength(1)
    expect(total.value).toBe(1)
    expect(total_pages.value).toBe(1)
  })

  it('fetchDetalhe e fetchDespesas usam estados de loading independentes', async () => {
    let resolveOperadora
    let resolveDespesas

    obterOperadora.mockReturnValue(new Promise((resolve) => {
      resolveOperadora = resolve
    }))
    obterDespesas.mockReturnValue(new Promise((resolve) => {
      resolveDespesas = resolve
    }))

    const {
      loading,
      despesasLoading,
      fetchDetalhe,
      fetchDespesas,
    } = useOperadoras()

    const detalhePromise = fetchDetalhe('123')
    const despesasPromise = fetchDespesas('123')

    expect(loading.value).toBe(true)
    expect(despesasLoading.value).toBe(true)

    resolveOperadora({ cnpj: '123', razao_social: 'Teste SA' })
    await detalhePromise

    expect(loading.value).toBe(false)
    expect(despesasLoading.value).toBe(true)

    resolveDespesas({ cnpj: '123', despesas: [{ ano: 2025, trimestre: 1, valor_despesas: 100 }] })
    await despesasPromise

    expect(despesasLoading.value).toBe(false)
  })

  it('fetchDespesas registra erro sem afetar error do detalhe', async () => {
    obterOperadora.mockResolvedValue({ cnpj: '123', razao_social: 'Teste SA' })
    obterDespesas.mockRejectedValue(new ApiError('Operadora não encontrada', 404))

    const { error, despesasError, fetchDetalhe, fetchDespesas } = useOperadoras()

    await fetchDetalhe('123')
    await fetchDespesas('123')

    expect(error.value).toBeNull()
    expect(despesasError.value).toBe('Operadora não encontrada')
  })

  it('setBusca reseta página para 1 e dispara busca com debounce', async () => {
    vi.useFakeTimers()
    listarOperadoras.mockResolvedValue({
      data: [],
      page: 1,
      limit: 20,
      total: 0,
      total_pages: 0,
    })

    const { page, setBusca } = useOperadoras()
    page.value = 3
    setBusca('UNIMED')

    expect(page.value).toBe(1)
    expect(listarOperadoras).not.toHaveBeenCalled()

    vi.advanceTimersByTime(300)
    await vi.runAllTimersAsync()

    expect(listarOperadoras).toHaveBeenCalledWith({
      page: 1,
      limit: 20,
      busca: 'UNIMED',
    })

    vi.useRealTimers()
  })
})
