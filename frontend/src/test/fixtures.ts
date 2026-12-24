// Sample API responses, shaped like the real ones for the seeded demo clients.
import type { Allocation, Client, RebalancePreview } from '../types'

export const avery: Client = {
  id: 1,
  name: 'Avery Morgan',
  riskProfile: 'CONSERVATIVE',
  createdAt: '2026-12-24T09:00:00Z',
}

export const jordan: Client = {
  id: 2,
  name: 'Jordan Blake',
  riskProfile: 'BALANCED',
  createdAt: '2026-12-24T09:00:00Z',
}

/** Avery: equity underweight, fixed income overweight, cash within tolerance. */
export const averyAllocation: Allocation = {
  clientId: 1,
  riskProfile: 'CONSERVATIVE',
  totalValue: 9114,
  allocations: [
    { assetClass: 'EQUITY', currentValue: 884, currentPercent: 9.7, targetPercent: 30, drift: -20.3 },
    { assetClass: 'FIXED_INCOME', currentValue: 7230, currentPercent: 79.33, targetPercent: 60, drift: 19.33 },
    { assetClass: 'CASH', currentValue: 1000, currentPercent: 10.97, targetPercent: 10, drift: 0.97 },
  ],
}

/** Jordan: on target. */
export const jordanAllocation: Allocation = {
  clientId: 2,
  riskProfile: 'BALANCED',
  totalValue: 9977.6,
  allocations: [
    { assetClass: 'EQUITY', currentValue: 5984, currentPercent: 59.97, targetPercent: 60, drift: -0.03 },
    { assetClass: 'FIXED_INCOME', currentValue: 3493.6, currentPercent: 35.01, targetPercent: 35, drift: 0.01 },
    { assetClass: 'CASH', currentValue: 500, currentPercent: 5.01, targetPercent: 5, drift: 0.01 },
  ],
}

/** Avery's preview: one approved SELL, one BUY flagged by suitability. */
export const averyPreview: RebalancePreview = {
  clientId: 1,
  riskProfile: 'CONSERVATIVE',
  trades: [
    { ticker: 'FIGOV', side: 'SELL', quantity: 73.0954, amount: 1761.6, status: 'APPROVED', violations: [] },
    {
      ticker: 'EQGRO',
      side: 'BUY',
      quantity: 20.9298,
      amount: 1850.19,
      status: 'FLAGGED',
      violations: [{ ruleName: 'SUITABILITY', message: 'Product risk 4 exceeds max 2 for CONSERVATIVE client.' }],
    },
  ],
}

export const noTradesPreview: RebalancePreview = { clientId: 2, riskProfile: 'BALANCED', trades: [] }

export const EMPTY_PORTFOLIO_MESSAGE =
  'Client has no holdings, so there is nothing to value or rebalance. Add holdings first.'
