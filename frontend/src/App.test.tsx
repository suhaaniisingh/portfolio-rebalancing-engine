import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { api, ApiError } from './api'
import App from './App'
import { avery, averyAllocation, averyPreview, jordan, jordanAllocation } from './test/fixtures'

/** The allocation endpoint answers with the right client's data, like the real API. */
function stubAllocations() {
  vi.spyOn(api, 'getAllocation').mockImplementation(async (clientId) =>
    clientId === avery.id ? averyAllocation : jordanAllocation,
  )
}

describe('App', () => {
  it('loads the clients, selects the first one and shows its allocation', async () => {
    vi.spyOn(api, 'getClients').mockResolvedValue([avery, jordan])
    stubAllocations()
    render(<App />)

    expect(screen.getByText('Loading clients…')).toBeInTheDocument()
    expect(await screen.findByRole('combobox', { name: 'Client' })).toHaveValue('1')
    expect(screen.getAllByRole('option').map((option) => option.textContent)).toEqual([
      'Avery Morgan (CONSERVATIVE)',
      'Jordan Blake (BALANCED)',
    ])
    expect(await screen.findByText('-20.30 pts')).toBeInTheDocument()
  })

  it("switching client loads that client's allocation and clears the previous preview", async () => {
    vi.spyOn(api, 'getClients').mockResolvedValue([avery, jordan])
    stubAllocations()
    vi.spyOn(api, 'previewRebalance').mockResolvedValue(averyPreview)
    render(<App />)

    await userEvent.click(await screen.findByRole('button', { name: 'Preview rebalance' }))
    expect(await screen.findByText('FLAGGED')).toBeInTheDocument()

    await userEvent.selectOptions(screen.getByRole('combobox', { name: 'Client' }), 'Jordan Blake (BALANCED)')

    expect(await screen.findByText('-0.03 pts')).toBeInTheDocument()
    expect(api.getAllocation).toHaveBeenLastCalledWith(jordan.id)
    expect(screen.queryByText('FLAGGED')).not.toBeInTheDocument()
  })

  it('shows an error when the clients cannot be loaded', async () => {
    vi.spyOn(api, 'getClients').mockRejectedValue(
      new ApiError(0, "Can't reach the API at http://localhost:8080. Is the backend running?"),
    )
    render(<App />)

    expect(await screen.findByRole('alert')).toHaveTextContent(
      "Couldn't load clients: Can't reach the API at http://localhost:8080. Is the backend running?",
    )
    expect(screen.queryByRole('combobox')).not.toBeInTheDocument()
  })

  it('says so when there are no clients yet', async () => {
    vi.spyOn(api, 'getClients').mockResolvedValue([])
    render(<App />)

    expect(await screen.findByText(/No clients yet/)).toBeInTheDocument()
  })
})
