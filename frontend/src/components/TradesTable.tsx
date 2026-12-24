import { formatMoney, formatQuantity } from '../format'
import type { TradePreview } from '../types'

export function TradesTable({ trades }: { trades: TradePreview[] }) {
  return (
    <table>
      <thead>
        <tr>
          <th>Ticker</th>
          <th>Side</th>
          <th className="num">Quantity</th>
          <th className="num">Amount</th>
          <th>Compliance</th>
        </tr>
      </thead>
      <tbody>
        {trades.map((trade) => (
          // A rebalance never proposes two trades on the same side of one ticker, so this is unique
          <tr key={`${trade.side}-${trade.ticker}`}>
            <td className="ticker">{trade.ticker}</td>
            <td>
              <span className={`side side-${trade.side.toLowerCase()}`}>{trade.side}</span>
            </td>
            <td className="num">{formatQuantity(trade.quantity)}</td>
            <td className="num">{formatMoney(trade.amount)}</td>
            <td>
              <span className={`badge badge-${trade.status.toLowerCase()}`}>{trade.status}</span>
              {trade.violations.length > 0 && (
                <ul className="violations">
                  {trade.violations.map((violation) => (
                    <li key={violation.ruleName}>
                      <strong>{violation.ruleName}:</strong> {violation.message}
                    </li>
                  ))}
                </ul>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
}
