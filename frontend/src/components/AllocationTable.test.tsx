import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { averyAllocation } from '../test/fixtures'
import type { Allocation } from '../types'
import { AllocationTable } from './AllocationTable'

const driftCell = (assetClass: string) => within(screen.getByRole('row', { name: new RegExp(assetClass) })).getByText(/pts/)

describe('AllocationTable', () => {
  it('shows current %, target % and drift for every asset class, and the total', () => {
    render(<AllocationTable allocation={averyAllocation} />)

    const equity = screen.getByRole('row', { name: /Equity/ })
    expect(within(equity).getByText('9.70%')).toBeInTheDocument()
    expect(within(equity).getByText('30.00%')).toBeInTheDocument()
    expect(within(equity).getByText('-20.30 pts')).toBeInTheDocument()
    expect(within(screen.getByRole('row', { name: /Total/ })).getByText('$9,114.00')).toBeInTheDocument()
  })

  it('highlights drift beyond 5 points and says which way it is off', () => {
    render(<AllocationTable allocation={averyAllocation} />)

    expect(driftCell('Equity').closest('td')).toHaveClass('drift-alert')
    expect(within(screen.getByRole('row', { name: /Equity/ })).getByText('Underweight')).toBeInTheDocument()
    expect(driftCell('Fixed income').closest('td')).toHaveClass('drift-alert')
    expect(within(screen.getByRole('row', { name: /Fixed income/ })).getByText('Overweight')).toBeInTheDocument()
  })

  it('does not highlight drift within tolerance', () => {
    render(<AllocationTable allocation={averyAllocation} />)

    expect(driftCell('Cash').closest('td')).not.toHaveClass('drift-alert')
    expect(within(screen.getByRole('row', { name: /Cash/ })).queryByText(/weight/)).not.toBeInTheDocument()
  })

  it('does not highlight drift of exactly 5 points, matching the engine (boundary)', () => {
    const atBoundary: Allocation = {
      ...averyAllocation,
      allocations: [{ assetClass: 'EQUITY', currentValue: 3200, currentPercent: 35, targetPercent: 30, drift: 5 }],
    }
    render(<AllocationTable allocation={atBoundary} />)

    expect(driftCell('Equity').closest('td')).not.toHaveClass('drift-alert')
  })
})
