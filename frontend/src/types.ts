// TypeScript mirrors of the backend's response DTOs (package com.portfolio.engine.dto).
// BigDecimal values arrive as JSON numbers; they are only displayed, never used for maths.

export type RiskProfile = 'CONSERVATIVE' | 'BALANCED' | 'GROWTH'
export type AssetClass = 'EQUITY' | 'FIXED_INCOME' | 'CASH'
export type TradeSide = 'BUY' | 'SELL'
export type ComplianceStatus = 'APPROVED' | 'FLAGGED'

export interface Client {
  id: number
  name: string
  riskProfile: RiskProfile
  createdAt: string
}

export interface AssetClassAllocation {
  assetClass: AssetClass
  currentValue: number
  currentPercent: number
  targetPercent: number
  /** current% - target%: positive means overweight, negative means underweight. */
  drift: number
}

export interface Allocation {
  clientId: number
  riskProfile: RiskProfile
  totalValue: number
  allocations: AssetClassAllocation[]
}

export interface Violation {
  ruleName: string
  message: string
}

export interface TradePreview {
  ticker: string
  side: TradeSide
  quantity: number
  amount: number
  status: ComplianceStatus
  violations: Violation[]
}

export interface RebalancePreview {
  clientId: number
  riskProfile: RiskProfile
  /** Empty when the portfolio is already within tolerance of its target. */
  trades: TradePreview[]
}

/** The backend's single error shape, from GlobalExceptionHandler. */
export interface ApiErrorBody {
  status: number
  message: string
  timestamp: string
}
