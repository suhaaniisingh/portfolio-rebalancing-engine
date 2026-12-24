import type { Allocation, ApiErrorBody, Client, RebalancePreview } from './types'

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'

/** A failed API call. status is 0 when the server couldn't be reached at all. */
export class ApiError extends Error {
  readonly status: number

  constructor(status: number, message: string) {
    super(message)
    this.status = status
  }
}

/**
 * Every API call goes through here, so the components only ever see either parsed data
 * or an ApiError carrying the server's own message.
 */
async function request<T>(path: string, method: 'GET' | 'POST' = 'GET'): Promise<T> {
  let response: Response
  try {
    response = await fetch(BASE_URL + path, { method })
  } catch {
    throw new ApiError(0, `Can't reach the API at ${BASE_URL}. Is the backend running?`)
  }

  if (!response.ok) {
    // The backend always sends {status, message, timestamp}; fall back in case something else answered
    const body = (await response.json().catch(() => null)) as ApiErrorBody | null
    throw new ApiError(response.status, body?.message ?? `Request failed with status ${response.status}`)
  }
  return (await response.json()) as T
}

export const api = {
  getClients: () => request<Client[]>('/api/clients'),
  getAllocation: (clientId: number) => request<Allocation>(`/api/clients/${clientId}/allocation`),
  previewRebalance: (clientId: number) =>
    request<RebalancePreview>(`/api/clients/${clientId}/rebalance/preview`, 'POST'),
}
