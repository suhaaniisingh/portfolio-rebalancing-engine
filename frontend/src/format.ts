import type { AssetClass } from './types'

const currency = new Intl.NumberFormat('en-CA', { style: 'currency', currency: 'CAD' })

export const formatMoney = (value: number) => currency.format(value)

export const formatPercent = (value: number) => `${value.toFixed(2)}%`

/** Drift in percentage points, always signed so overweight (+) and underweight (−) are obvious. */
export const formatDrift = (value: number) => `${value > 0 ? '+' : ''}${value.toFixed(2)} pts`

/** Quantities allow fractional units at 4 decimal places, matching the backend. */
export const formatQuantity = (value: number) => value.toFixed(4)

const ASSET_CLASS_LABELS: Record<AssetClass, string> = {
  EQUITY: 'Equity',
  FIXED_INCOME: 'Fixed income',
  CASH: 'Cash',
}

export const formatAssetClass = (assetClass: AssetClass) => ASSET_CLASS_LABELS[assetClass]
