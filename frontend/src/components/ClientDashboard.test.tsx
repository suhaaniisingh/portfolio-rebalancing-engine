import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { describe, expect, it, vi } from 'vitest'
import { api, ApiError } from '../api'
import {
  avery,
  averyAllocation,
  averyPreview,
  EMPTY_PORTFOLIO_MESSAGE,
  noTradesPreview,
} from '../test/fixtures'
import type { RebalancePreview } from '../types'
import { ClientDashboard } from './ClientDashboard'

describe('ClientDashboard', () => {
  it('shows a loading message, then the allocation', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    render(<ClientDashboard client={avery} />)

    expect(screen.getByText('Loading allocation…')).toBeInTheDocument()
    expect(await screen.findByRole('heading', { name: 'Allocation' })).toBeInTheDocument()
    expect(screen.getByText('-20.30 pts')).toBeInTheDocument()
    expect(api.getAllocation).toHaveBeenCalledWith(1)
  })

  it("shows the API's message, and no preview button, for an empty portfolio (400)", async () => {
    vi.spyOn(api, 'getAllocation').mockRejectedValue(new ApiError(400, EMPTY_PORTFOLIO_MESSAGE))
    render(<ClientDashboard client={avery} />)

    expect(await screen.findByRole('heading', { name: 'Empty portfolio' })).toBeInTheDocument()
    expect(screen.getByText(EMPTY_PORTFOLIO_MESSAGE)).toBeInTheDocument()
    expect(screen.queryByRole('alert')).not.toBeInTheDocument()
    expect(screen.queryByRole('button', { name: 'Preview rebalance' })).not.toBeInTheDocument()
  })

  it('shows an error for any other failure loading the allocation', async () => {
    vi.spyOn(api, 'getAllocation').mockRejectedValue(new ApiError(500, 'An unexpected error occurred'))
    render(<ClientDashboard client={avery} />)

    expect(await screen.findByRole('alert')).toHaveTextContent(
      "Couldn't load the allocation: An unexpected error occurred",
    )
  })

  it('runs the preview on click and shows each trade with its compliance status', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    vi.spyOn(api, 'previewRebalance').mockResolvedValue(averyPreview)
    render(<ClientDashboard client={avery} />)

    await userEvent.click(await screen.findByRole('button', { name: 'Preview rebalance' }))

    expect(api.previewRebalance).toHaveBeenCalledWith(1)
    expect(await screen.findByText('APPROVED')).toBeInTheDocument()
    expect(screen.getByText('FLAGGED')).toBeInTheDocument()
    expect(screen.getByText(/Product risk 4 exceeds max 2/)).toBeInTheDocument()
  })

  it('does not call the preview endpoint until the button is clicked', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    const preview = vi.spyOn(api, 'previewRebalance')
    render(<ClientDashboard client={avery} />)

    await screen.findByRole('button', { name: 'Preview rebalance' })
    expect(preview).not.toHaveBeenCalled()
  })

  it('disables the button while the preview is running', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    let finish: (preview: RebalancePreview) => void = () => {}
    vi.spyOn(api, 'previewRebalance').mockReturnValue(new Promise((resolve) => (finish = resolve)))
    render(<ClientDashboard client={avery} />)

    await userEvent.click(await screen.findByRole('button', { name: 'Preview rebalance' }))

    expect(screen.getByRole('button', { name: 'Running…' })).toBeDisabled()
    finish(averyPreview)
    expect(await screen.findByRole('button', { name: 'Preview rebalance' })).toBeEnabled()
  })

  it('says no trades are needed when the portfolio is within tolerance', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    vi.spyOn(api, 'previewRebalance').mockResolvedValue(noTradesPreview)
    render(<ClientDashboard client={avery} />)

    await userEvent.click(await screen.findByRole('button', { name: 'Preview rebalance' }))

    expect(await screen.findByText(/no trades are needed/)).toBeInTheDocument()
    expect(screen.queryByText('Ticker')).not.toBeInTheDocument()
  })

  it('shows an error when the preview fails', async () => {
    vi.spyOn(api, 'getAllocation').mockResolvedValue(averyAllocation)
    vi.spyOn(api, 'previewRebalance').mockRejectedValue(new ApiError(0, "Can't reach the API"))
    render(<ClientDashboard client={avery} />)

    await userEvent.click(await screen.findByRole('button', { name: 'Preview rebalance' }))

    expect(await screen.findByRole('alert')).toHaveTextContent("Couldn't preview the rebalance: Can't reach the API")
  })
})
