import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { cancelOrder, fetchMyOrders } from '../api/orders'
import Alert from '../components/Alert'
import StatusBadge from '../components/StatusBadge'
import { getErrorMessage } from '../utils/errors'
import { formatDateTime, formatMoney } from '../utils/format'
import { cardClass, secondaryButton } from '../utils/ui'
import { useState } from 'react'

export default function Orders() {
  const queryClient = useQueryClient()
  const [error, setError] = useState('')

  const { data: orders = [], isLoading, isError, error: loadError } = useQuery({
    queryKey: ['orders'],
    queryFn: fetchMyOrders,
  })

  const cancelMutation = useMutation({
    mutationFn: cancelOrder,
    onSuccess: () => {
      setError('')
      queryClient.invalidateQueries({ queryKey: ['orders'] })
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  function onCancel(order) {
    const refundNote = order.paymentStatus === 'PAID' ? ' Your payment will be refunded.' : ''
    if (window.confirm(`Cancel order #${order.id}?${refundNote}`)) cancelMutation.mutate(order.id)
  }

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(loadError)}</Alert>

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">My orders</h1>
      <Alert>{error}</Alert>

      {orders.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          No orders yet.{' '}
          <Link to="/" className="font-medium text-brand-700">
            Start shopping
          </Link>
        </p>
      )}

      {orders.map((o) => (
        <article key={o.id} className={`${cardClass} space-y-3`}>
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div>
              <p className="font-semibold">
                Order #{o.id} <span className="font-normal text-slate-500">from {o.farmerName}</span>
              </p>
              <p className="text-xs text-slate-400">{formatDateTime(o.createdAt)}</p>
            </div>
            <div className="flex gap-2">
              <StatusBadge value={o.status} />
              <StatusBadge value={o.paymentStatus} />
            </div>
          </div>

          <p className="text-sm text-slate-600">
            {o.items.map((i) => `${i.productName} (${i.quantityKg} kg)`).join(', ')}
          </p>

          <div className="flex flex-wrap items-center justify-between gap-2">
            <p className="font-bold text-brand-700">{formatMoney(o.totalAmount)}</p>
            <div className="flex gap-2">
              <Link to={`/orders/${o.id}`} className={secondaryButton}>
                Details
              </Link>
              {o.paymentStatus === 'PENDING' && o.status !== 'CANCELLED' && (
                <Link
                  to={`/pay/${o.checkoutId}`}
                  className="rounded-lg bg-brand-700 px-4 py-2 text-sm font-medium text-white hover:bg-brand-600"
                >
                  Pay now
                </Link>
              )}
              {['PLACED', 'PACKED'].includes(o.status) && (
                <button onClick={() => onCancel(o)} disabled={cancelMutation.isPending} className={secondaryButton}>
                  Cancel
                </button>
              )}
            </div>
          </div>
        </article>
      ))}
    </div>
  )
}