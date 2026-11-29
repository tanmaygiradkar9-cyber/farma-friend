import { useQuery } from '@tanstack/react-query'
import { fetchInsight } from '../api/farmer'
import { formatDate, formatMoney } from '../utils/format'

const STYLES = {
  FAIR: 'bg-green-50 text-green-800',
  ABOVE_MARKET: 'bg-amber-50 text-amber-800',
  BELOW_MARKET: 'bg-blue-50 text-blue-800',
  NO_REFERENCE: 'bg-slate-100 text-slate-600',
}

const TITLES = {
  FAIR: 'Fair price',
  ABOVE_MARKET: 'Above the mandi rate',
  BELOW_MARKET: 'Below the mandi rate',
  NO_REFERENCE: 'No mandi rate yet',
}

export default function PriceInsight({ productId }) {
  const { data, isLoading, isError } = useQuery({
    queryKey: ['insight', String(productId)],
    queryFn: () => fetchInsight(productId),
    enabled: Boolean(productId),
  })

  if (!productId) return <p className="text-sm text-slate-400">Add a product to check its price.</p>
  if (isLoading) return <p className="text-sm text-slate-400">Checking the mandi rate...</p>
  if (isError) return <p className="text-sm text-slate-400">Could not check the mandi rate.</p>

  return (
    <div className={`rounded-xl p-3 text-sm ${STYLES[data.verdict]}`}>
      <p className="font-semibold">{TITLES[data.verdict]}</p>
      <p>{data.message}</p>
      {data.mandiPricePerKg != null && (
        <p className="mt-1 text-xs opacity-80">
          Your price {formatMoney(data.yourPricePerKg)} against {formatMoney(data.mandiPricePerKg)} at{' '}
          {data.mandiName} on {formatDate(data.priceDate)}
          {data.stale ? ' (old data)' : ''}
        </p>
      )}
    </div>
  )
}