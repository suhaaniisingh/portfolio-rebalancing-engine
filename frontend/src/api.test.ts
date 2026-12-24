import { describe, expect, it, vi } from 'vitest'
import { api, ApiError } from './api'

/** Replaces the browser's fetch with a fake that returns the given response. */
function stubFetch(response: Response | Error) {
  const fetchMock = vi.fn(() => (response instanceof Error ? Promise.reject(response) : Promise.resolve(response)))
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

const json = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })

describe('api', () => {
  it('returns the parsed body and calls the right URL and method', async () => {
    const fetchMock = stubFetch(json({ clientId: 1, riskProfile: 'CONSERVATIVE', trades: [] }))

    const preview = await api.previewRebalance(1)

    expect(preview.trades).toEqual([])
    expect(fetchMock).toHaveBeenCalledWith('http://localhost:8080/api/clients/1/rebalance/preview', { method: 'POST' })
  })

  it("turns an error response into an ApiError carrying the server's message", async () => {
    stubFetch(json({ status: 404, message: 'Client 99 not found', timestamp: '2026-12-24T09:00:00Z' }, 404))

    const error = await api.getAllocation(99).catch((e: unknown) => e)

    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({ status: 404, message: 'Client 99 not found' })
  })

  it('falls back to a generic message when the error body is not JSON', async () => {
    stubFetch(new Response('Bad Gateway', { status: 502 }))

    await expect(api.getClients()).rejects.toMatchObject({ status: 502, message: 'Request failed with status 502' })
  })

  it('reports status 0 when the backend cannot be reached', async () => {
    stubFetch(new TypeError('Failed to fetch'))

    await expect(api.getClients()).rejects.toMatchObject({
      status: 0,
      message: "Can't reach the API at http://localhost:8080. Is the backend running?",
    })
  })
})
