const API_BASE = import.meta.env.VITE_API_URL || ''

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.status = status
  }
}

async function handleResponse(response) {
  if (response.ok) {
    return response.json()
  }

  let message = 'Erro ao comunicar com a API.'
  try {
    const body = await response.json()
    if (body.detail) {
      message = typeof body.detail === 'string'
        ? body.detail
        : JSON.stringify(body.detail)
    }
  } catch {
    // resposta não-JSON
  }

  throw new ApiError(message, response.status)
}

export async function apiFetch(path, options = {}) {
  try {
    const response = await fetch(`${API_BASE}${path}`, options)
    return handleResponse(response)
  } catch (err) {
    if (err instanceof ApiError) throw err
    throw new ApiError('Não foi possível conectar à API. Verifique se o servidor está em execução.', 0)
  }
}
