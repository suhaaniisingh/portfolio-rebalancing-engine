import { useEffect, useState } from 'react'
import { api, ApiError } from '../api'
import type { AsyncState } from '../asyncState'
import type { Allocation, Client, RebalancePreview } from '../types'
import { AllocationTable } from './AllocationTable'
import { StatusMessage } from './StatusMessage'
import { TradesTable } from './TradesTable'

/**
 * Everything shown for one client. App renders this with key={client.id}, so switching client
 * mounts a fresh instance: the allocation reloads and the previous client's preview is discarded.
 */
export function ClientDashboard({ client }: { client: Client }) {
  const [allocation, setAllocation] = useState<AsyncState<Allocation>>({ status: 'loading' })
  const [preview, setPreview] = useState<AsyncState<RebalancePreview>>({ status: 'idle' })

  useEffect(() => {
    // Ignore a response that arrives after this component has gone (e.g. the user switched client)
    let ignore = false
    api
      .getAllocation(client.id)
      .then((data) => {
        if (!ignore) setAllocation({ status: 'success', data })
      })
      .catch((error: ApiError) => {
        if (!ignore) setAllocation({ status: 'error', error })
      })
    return () => {
      ignore = true
    }
  }, [client.id])

  async function runPreview() {
    setPreview({ status: 'loading' })
    try {
      setPreview({ status: 'success', data: await api.previewRebalance(client.id) })
    } catch (error) {
      setPreview({ status: 'error', error: error as ApiError })
    }
  }

  if (allocation.status === 'loading' || allocation.status === 'idle') {
    return <StatusMessage kind="loading">Loading allocation…</StatusMessage>
  }

  if (allocation.status === 'error') {
    // The API answers 400 when the client holds nothing: an expected state, not a failure
    return allocation.error.status === 400 ? (
      <section className="card">
        <h2>Empty portfolio</h2>
        <StatusMessage kind="info">{allocation.error.message}</StatusMessage>
      </section>
    ) : (
      <StatusMessage kind="error">Couldn't load the allocation: {allocation.error.message}</StatusMessage>
    )
  }

  return (
    <>
      <section className="card">
        <h2>Allocation</h2>
        <p className="subtitle">
          {client.riskProfile} target mix. Drift beyond ±5 points is highlighted and triggers a rebalance.
        </p>
        <AllocationTable allocation={allocation.data} />
      </section>

      <section className="card">
        <div className="card-header">
          <div>
            <h2>Rebalance preview</h2>
            <p className="subtitle">Proposed trades and their pre-trade compliance check. Holdings are not changed.</p>
          </div>
          <button onClick={runPreview} disabled={preview.status === 'loading'}>
            {preview.status === 'loading' ? 'Running…' : 'Preview rebalance'}
          </button>
        </div>
        <PreviewResult preview={preview} />
      </section>
    </>
  )
}

function PreviewResult({ preview }: { preview: AsyncState<RebalancePreview> }) {
  switch (preview.status) {
    case 'idle':
      return null
    case 'loading':
      return <StatusMessage kind="loading">Running the rebalancing engine and compliance checks…</StatusMessage>
    case 'error':
      return <StatusMessage kind="error">Couldn't preview the rebalance: {preview.error.message}</StatusMessage>
    case 'success':
      return preview.data.trades.length === 0 ? (
        <StatusMessage kind="info">Every asset class is within tolerance of its target, so no trades are needed.</StatusMessage>
      ) : (
        <TradesTable trades={preview.data.trades} />
      )
  }
}
