import { useEffect, useState } from 'react'
import { api, ApiError } from './api'
import type { AsyncState } from './asyncState'
import { ClientDashboard } from './components/ClientDashboard'
import { ClientPicker } from './components/ClientPicker'
import { StatusMessage } from './components/StatusMessage'
import type { Client } from './types'

/** Top of the state tree: the client list, and which client is selected. */
export default function App() {
  const [clients, setClients] = useState<AsyncState<Client[]>>({ status: 'loading' })
  const [selectedId, setSelectedId] = useState<number | null>(null)

  useEffect(() => {
    api
      .getClients()
      .then((data) => {
        setClients({ status: 'success', data })
        setSelectedId(data[0]?.id ?? null)
      })
      .catch((error: ApiError) => setClients({ status: 'error', error }))
  }, [])

  const selectedClient = clients.status === 'success' ? clients.data.find((c) => c.id === selectedId) : undefined

  return (
    <main>
      <header className="page-header">
        <div>
          <h1>Portfolio Rebalancing</h1>
          <p className="subtitle">Drift detected → trades proposed → pre-trade compliance check</p>
        </div>
        {clients.status === 'success' && selectedId !== null && (
          <ClientPicker clients={clients.data} selectedId={selectedId} onSelect={setSelectedId} />
        )}
      </header>

      {clients.status === 'loading' && <StatusMessage kind="loading">Loading clients…</StatusMessage>}
      {clients.status === 'error' && (
        <StatusMessage kind="error">Couldn't load clients: {clients.error.message}</StatusMessage>
      )}
      {clients.status === 'success' && clients.data.length === 0 && (
        <StatusMessage kind="info">No clients yet. Create one with POST /api/clients.</StatusMessage>
      )}
      {selectedClient && <ClientDashboard key={selectedClient.id} client={selectedClient} />}
    </main>
  )
}
