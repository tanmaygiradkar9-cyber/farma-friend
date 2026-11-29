import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ChevronDown, ChevronUp } from 'lucide-react'
import { Link } from 'react-router-dom'
import { convertBooking, fetchDashboard, fetchProductBookings, harvestFailed } from '../../api/farmer'
import Alert from '../../components/Alert'
import StatusBadge from '../../components/StatusBadge'
import { getErrorMessage } from '../../utils/errors'
import { formatDate, formatMoney } from '../../utils/format'
import { cardClass, secondaryButton } from '../../utils/ui'

// en-CA gives a YYYY-MM-DD string in the local time zone, which compares correctly with the harvest date
const todayLocal = () => new Date().toLocaleDateString('en-CA')

export default function FarmerPreBookings() {
  const [notice, setNotice] = useState(null)

  // The dashboard already lists every product that has open pre-bookings
  const { data, isLoading, isError, error } = useQuery({ queryKey: ['farmer-dashboard'], queryFn: fetchDashboard })

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(error)}</Alert>

  const demand = data.preBookingDemand

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold">Pre-bookings</h1>
        <p className="text-sm text-slate-500">
          Buyers who booked before harvest. Their price is locked and the stock is reserved for them.
        </p>
      </div>

      <Alert type={notice?.type}>{notice?.text}</Alert>

      {demand.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          No open pre-bookings. Add a product with a future harvest date to open pre-booking.{' '}
          <Link to="/farmer/products/new" className="font-medium text-brand-700">
            Add a product
          </Link>
        </p>
      )}

      {demand.map((d) => (
        <DemandCard key={d.productId} demand={d} onNotice={setNotice} />
      ))}
    </div>
  )
}

function DemandCard({ demand, onNotice }) {
  const queryClient = useQueryClient()
  const [open, setOpen] = useState(false)
  const harvestReached = demand.harvestDate <= todayLocal()

  // The booking list is loaded only when the card is opened
  const { data: bookings = [], isLoading } = useQuery({
    queryKey: ['product-bookings', demand.productId],
    queryFn: () => fetchProductBookings(demand.productId),
    enabled: open,
  })

  const refresh = () =>
    ['farmer-dashboard', 'product-bookings', 'farmer-orders', 'my-products', 'products'].forEach((key) =>
      queryClient.invalidateQueries({ queryKey: [key] }),
    )

  const convertMutation = useMutation({
    mutationFn: convertBooking,
    onSuccess: () => {
      onNotice({ type: 'success', text: 'Converted to an order. You will find it under Orders.' })
      refresh()
    },
    onError: (err) => onNotice({ type: 'error', text: getErrorMessage(err) }),
  })

  const failMutation = useMutation({
    mutationFn: () => harvestFailed(demand.productId),
    onSuccess: (result) => {
      onNotice({
        type: 'success',
        text: `${result.cancelledBookings} booking(s) cancelled (${result.affectedKg} kg). ${result.productName} is off sale.`,
      })
      refresh()
    },
    onError: (err) => onNotice({ type: 'error', text: getErrorMessage(err) }),
  })

  function onHarvestFailed() {
    const ok = window.confirm(
      `Mark the harvest of "${demand.productName}" as failed?\n\n` +
        `All ${demand.bookings} open booking(s) will be cancelled, the buyers will be told, ` +
        'and the product is taken off sale. This cannot be undone.',
    )
    if (ok) failMutation.mutate()
  }

  return (
    <article className={`${cardClass} space-y-3`}>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <Link to={`/farmer/products/${demand.productId}/edit`} className="text-lg font-semibold hover:text-brand-700">
            {demand.productName}
          </Link>
          <p className="text-sm text-slate-500">
            Harvest on {formatDate(demand.harvestDate)}
            {harvestReached && <span className="ml-2 text-green-700">(date reached)</span>}
          </p>
        </div>
        <p className="text-right">
          <span className="text-2xl font-bold text-amber-600">{demand.bookedKg} kg</span>
          <br />
          <span className="text-xs text-slate-500">{demand.bookings} booking(s)</span>
        </p>
      </div>

      <div className="flex flex-wrap gap-2">
        <button onClick={() => setOpen(!open)} className={`${secondaryButton} flex items-center gap-1`}>
          {open ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
          {open ? 'Hide bookings' : 'Show bookings'}
        </button>
        <button
          onClick={onHarvestFailed}
          disabled={failMutation.isPending}
          className="rounded-lg border border-red-300 px-4 py-2 text-sm font-medium text-red-700 hover:bg-red-50 disabled:opacity-60"
        >
          {failMutation.isPending ? 'Cancelling...' : 'Harvest failed'}
        </button>
      </div>

      {open && (
        <div className="space-y-2 border-t pt-3">
          {isLoading && <p className="text-sm text-slate-400">Loading...</p>}

          {bookings.map((b) => {
            const converting = convertMutation.isPending && convertMutation.variables === b.id
            return (
              <div key={b.id} className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-slate-50 p-3 text-sm">
                <div>
                  <p className="font-medium">
                    Buyer #{b.buyerId}: {b.quantityKg} kg at {formatMoney(b.priceAtBooking)} / kg
                  </p>
                  {b.status === 'CANCELLED' && b.cancelReason && (
                    <p className="text-xs text-slate-500">
                      {b.cancelReason === 'HARVEST_FAILED' ? 'Cancelled: harvest failed' : 'Cancelled by the buyer'}
                    </p>
                  )}
                  {b.status === 'CONVERTED' && b.orderId && (
                    <p className="text-xs text-slate-500">Became order #{b.orderId}</p>
                  )}
                </div>

                <div className="flex items-center gap-2">
                  <StatusBadge value={b.status} />
                  {b.status === 'BOOKED' &&
                    (harvestReached ? (
                      <button
                        onClick={() => convertMutation.mutate(b.id)}
                        disabled={converting}
                        className="rounded-lg bg-brand-700 px-3 py-1.5 text-xs font-medium text-white hover:bg-brand-600 disabled:opacity-60"
                      >
                        {converting ? 'Converting...' : 'Convert to order'}
                      </button>
                    ) : (
                      <span className="text-xs text-slate-400">Available on harvest date</span>
                    ))}
                </div>
              </div>
            )
          })}
        </div>
      )}
    </article>
  )
}