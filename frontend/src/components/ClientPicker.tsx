import type { Client } from '../types'

interface Props {
  clients: Client[]
  selectedId: number
  onSelect: (clientId: number) => void
}

/** A controlled dropdown: the selected id lives in App, and changes go back up through onSelect. */
export function ClientPicker({ clients, selectedId, onSelect }: Props) {
  return (
    <label className="client-picker">
      <span>Client</span>
      <select value={selectedId} onChange={(event) => onSelect(Number(event.target.value))}>
        {clients.map((client) => (
          <option key={client.id} value={client.id}>
            {client.name} ({client.riskProfile})
          </option>
        ))}
      </select>
    </label>
  )
}
