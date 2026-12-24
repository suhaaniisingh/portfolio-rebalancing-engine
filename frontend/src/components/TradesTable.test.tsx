import { render, screen, within } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { averyPreview } from '../test/fixtures'
import type { TradePreview } from '../types'
import { TradesTable } from './TradesTable'

describe('TradesTable', () => {
  it('shows ticker, side, quantity and amount for each trade', () => {
    render(<TradesTable trades={averyPreview.trades} />)

    const sell = screen.getByRole('row', { name: /FIGOV/ })
    expect(within(sell).getByText('SELL')).toBeInTheDocument()
    expect(within(sell).getByText('73.0954')).toBeInTheDocument()
    expect(within(sell).getByText('$1,761.60')).toBeInTheDocument()
  })

  it('shows an APPROVED badge and no violations for an approved trade', () => {
    render(<TradesTable trades={averyPreview.trades} />)

    const sell = screen.getByRole('row', { name: /FIGOV/ })
    expect(within(sell).getByText('APPROVED')).toHaveClass('badge-approved')
    expect(within(sell).queryByRole('list')).not.toBeInTheDocument()
  })

  it('shows a FLAGGED badge with the violation message for a flagged trade', () => {
    render(<TradesTable trades={averyPreview.trades} />)

    const buy = screen.getByRole('row', { name: /EQGRO/ })
    expect(within(buy).getByText('FLAGGED')).toHaveClass('badge-flagged')
    expect(within(buy).getByRole('listitem')).toHaveTextContent(
      'SUITABILITY: Product risk 4 exceeds max 2 for CONSERVATIVE client.',
    )
  })

  it('lists every violation when several rules flag the same trade', () => {
    const doublyFlagged: TradePreview = {
      ...averyPreview.trades[1],
      violations: [
        { ruleName: 'SUITABILITY', message: 'Product risk 4 exceeds max 2 for CONSERVATIVE client.' },
        { ruleName: 'CONCENTRATION', message: 'Product EQGRO would be 55.00% of the portfolio after this trade, exceeding max 40%.' },
      ],
    }
    render(<TradesTable trades={[doublyFlagged]} />)

    expect(screen.getAllByRole('listitem').map((item) => item.textContent)).toEqual([
      'SUITABILITY: Product risk 4 exceeds max 2 for CONSERVATIVE client.',
      'CONCENTRATION: Product EQGRO would be 55.00% of the portfolio after this trade, exceeding max 40%.',
    ])
  })
})
