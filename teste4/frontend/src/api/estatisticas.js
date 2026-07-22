import { apiFetch } from './client.js'

export function obterEstatisticas() {
  return apiFetch('/api/estatisticas')
}
