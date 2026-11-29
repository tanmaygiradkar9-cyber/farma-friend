import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { cancelPreBooking, fetchMyPreBookings } from '../api/orders'
import Alert from '../components/Alert'
import StatusBadge from '../components/StatusBadge'
import { getErrorMessage } from '../utils/errors'
import { formatDate, formatMoney } from '../utils/format'
import { cardClass, secondaryButton } from '../utils/ui'

export default function BuyerPreBookings() {
  const queryClient = useQueryClient()
  const [error, setError] = useState('')

  const { data: bookings = [], isLoading, isError, error: loadError } = useQuery({
    queryKey: ['prebookings-my'],
    queryFn: fetchMyPreBookings,
  })

  const cancelMutation = useMutation({
    mutationFn: cancelPreBooking,
    onSuccess: () => {
      setError('')
      queryClient.invalidateQueries({ queryKey: ['prebookings-my'] })
      queryClient.invalidateQueries({ queryKey: ['stock'] })
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  function onCancel(booking) {
    if (window.confirm(`Cancel your pre-booking of ${booking.quantityKg} kg ${booking.productName}?`)) {
      cancelMutation.mutate(booking.id)
    }
  }

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(loadError)}</Alert>

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold">My pre-bookings</h1>
        <p className="text-sm text-slate-500">
          You booked before harvest. Your price is locked, and the booking becomes an order on the harvest date.
        </p>
      </div>
      <Alert>{error}</Alert>

      {bookings.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          No pre-bookings yet. Look for the amber <b>Pre-book</b> tag in the{' '}
          <Link to="/" className="font-medium text-brand-700">
            marketplace
          </Link>
          .
        </p>
      )}

      {bookings.map((b) => (
        <article key={b.id} className={`${cardClass} flex flex-wrap items-center justify-between gap-3`}>
          <div>
            <Link to={`/products/${b.productId}`} className="font-semibold hover:text-brand-700">
              {b.productName}
            </Link>
            <p className="text-sm text-slate-600">
              {b.quantityKg} kg at {formatMoney(b.priceAtBooking)} / kg (locked)
            </p>
            <p className="text-xs text-slate-500">Harvest on {formatDate(b.harvestDate)}</p>
            {b.status === 'CANCELLED' && (
              <p className="text-xs text-red-600">
                {b.cancelReason === 'HARVEST_FAILED'
                  ? 'Cancelled: the farmer reported that the harvest failed.'
                  : 'Cancelled by you.'}
              </p>
            )}
          </div>

          <div className="flex items-center gap-2">
            <StatusBadge value={b.status} />
            {b.status === 'CONVERTED' && b.orderId && (
              <Link to={`/orders/${b.orderId}`} className={secondaryButton}>
                View order #{b.orderId}
              </Link>
            )}
            {b.status === 'BOOKED' && (
              <button onClick={() => onCancel(b)} disabled={cancelMutation.isPending} className={secondaryButton}>
                Cancel
              </button>
            )}
          </div>
        </article>
      ))}
    </div>
  )
}