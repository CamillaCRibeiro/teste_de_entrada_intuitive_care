import { apiFetch } from './client.js'

export function listarOperadoras({ page = 1, limit = 20, busca = '' } = {}) {
  const params = new URLSearchParams({ page, limit })
  if (busca) params.set('busca', busca)
  return apiFetch(`/api/operadoras?${params}`)
}

export function obterOperadora(cnpj) {
  return apiFetch(`/api/operadoras/${encodeURIComponent(cnpj)}`)
}

export function obterDespesas(cnpj) {
  return apiFetch(`/api/operadoras/${encodeURIComponent(cnpj)}/despesas`)
}
