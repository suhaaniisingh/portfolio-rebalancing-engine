import { formatAssetClass, formatDrift, formatMoney, formatPercent } from '../format'
import type { Allocation } from '../types'

/** Same 5-point tolerance as RebalancingEngine.DRIFT_TOLERANCE_PERCENT: beyond it, the engine trades. */
const DRIFT_TOLERANCE_POINTS = 5

export function AllocationTable({ allocation }: { allocation: Allocation }) {
  return (
    <table>
      <thead>
        <tr>
          <th>Asset class</th>
          <th className="num">Value</th>
          <th className="num">Current</th>
          <th className="num">Target</th>
          <th className="num">Drift</th>
        </tr>
      </thead>
      <tbody>
        {allocation.allocations.map((row) => {
          const outOfTolerance = Math.abs(row.drift) > DRIFT_TOLERANCE_POINTS
          return (
            <tr key={row.assetClass}>
              <td>{formatAssetClass(row.assetClass)}</td>
              <td className="num">{formatMoney(row.currentValue)}</td>
              <td className="num">{formatPercent(row.currentPercent)}</td>
              <td className="num">{formatPercent(row.targetPercent)}</td>
              <td className={`num ${outOfTolerance ? 'drift-alert' : ''}`}>
                {formatDrift(row.drift)}
                {outOfTolerance && <span className="drift-tag">{row.drift > 0 ? 'Overweight' : 'Underweight'}</span>}
              </td>
            </tr>
          )
        })}
      </tbody>
      <tfoot>
        <tr>
          <td>Total</td>
          <td className="num">{formatMoney(allocation.totalValue)}</td>
          <td colSpan={3} />
        </tr>
      </tfoot>
    </table>
  )
}
