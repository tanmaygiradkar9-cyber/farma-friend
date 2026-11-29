import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { MapPin, Phone } from 'lucide-react'
import { fetchFarmerOrders, updateOrderStatus } from '../../api/farmer'
import Alert from '../../components/Alert'
import StatusBadge from '../../components/StatusBadge'
import { getErrorMessage } from '../../utils/errors'
import { formatDateTime, formatMoney, titleCase } from '../../utils/format'
import { cardClass, primaryButton } from '../../utils/ui'

const FILTERS = ['ALL', 'PLACED', 'PACKED', 'SHIPPED', 'DELIVERED', 'CANCELLED']

// The one step the farmer can take next, or a reason why there is none yet
function nextAction(order) {
  if (order.status === 'PLACED') {
    return order.paymentStatus === 'PAID'
      ? { next: 'PACKED', label: 'Mark as packed' }
      : { waiting: 'Waiting for the buyer to pay' }
  }
  if (order.status === 'PACKED') return { next: 'SHIPPED', label: 'Mark as shipped' }
  if (order.status === 'SHIPPED') return { next: 'DELIVERED', label: 'Mark as delivered' }
  return null
}

export default function FarmerOrders() {
  const queryClient = useQueryClient()
  const [filter, setFilter] = useState('ALL')
  const [error, setError] = useState('')

  // Checked again every 20 seconds, so new orders and payments show up without a refresh
  const { data: orders = [], isLoading, isError, error: loadError } = useQuery({
    queryKey: ['farmer-orders'],
    queryFn: fetchFarmerOrders,
    refetchInterval: 20000,
  })

  const statusMutation = useMutation({
    mutationFn: ({ id, status }) => updateOrderStatus(id, status),
    onSuccess: () => {
      setError('')
      queryClient.invalidateQueries({ queryKey: ['farmer-orders'] })
      queryClient.invalidateQueries({ queryKey: ['farmer-dashboard'] })
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  function onAction(order, action) {
    if (window.confirm(`${action.label} for order #${order.id}?`)) {
      statusMutation.mutate({ id: order.id, status: action.next })
    }
  }

  const count = (status) => (status === 'ALL' ? orders.length : orders.filter((o) => o.status === status).length)
  const visible = filter === 'ALL' ? orders : orders.filter((o) => o.status === filter)

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(loadError)}</Alert>

  return (
    <div className="space-y-4">
      <h1 className="text-2xl font-bold">Orders</h1>

      <div className="flex flex-wrap gap-2">
        {FILTERS.map((f) => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`rounded-lg px-3 py-1.5 text-sm font-medium ${
              filter === f ? 'bg-brand-700 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
            }`}
          >
            {f === 'ALL' ? 'All' : titleCase(f)} ({count(f)})
          </button>
        ))}
      </div>

      <Alert>{error}</Alert>

      {visible.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          No orders here.
        </p>
      )}

      {visible.map((o) => {
        const action = nextAction(o)
        const address = o.shippingAddress
        const busy = statusMutation.isPending && statusMutation.variables?.id === o.id

        return (
          <article key={o.id} className={`${cardClass} space-y-4`}>
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div>
                <p className="font-semibold">Order #{o.id}</p>
                <p className="text-xs text-slate-400">{formatDateTime(o.createdAt)}</p>
              </div>
              <div className="flex gap-2">
                <StatusBadge value={o.status} />
                <StatusBadge value={o.paymentStatus} />
              </div>
            </div>

            <div className="grid gap-4 md:grid-cols-2">
              <div>
                <p className="mb-1 text-xs font-semibold uppercase text-slate-400">Items</p>
                <ul className="space-y-1 text-sm">
                  {o.items.map((i) => (
                    <li key={i.productId} className="flex justify-between">
                      <span>
                        {i.productName} <span className="text-slate-500">x {i.quantityKg} kg</span>
                      </span>
                      <span>{formatMoney(i.lineTotal)}</span>
                    </li>
                  ))}
                </ul>
                <p className="mt-2 flex justify-between border-t pt-2 font-bold">
                  <span>Total</span>
                  <span className="text-brand-700">{formatMoney(o.totalAmount)}</span>
                </p>
              </div>

              <div className="text-sm">
                <p className="mb-1 text-xs font-semibold uppercase text-slate-400">Deliver to</p>
                {address ? (
                  <>
                    <p className="font-medium">{address.fullName}</p>
                    <a href={`tel:${address.phone}`} className="flex items-center gap-1 text-brand-700">
                      <Phone size={14} /> {address.phone}
                    </a>
                    <p className="mt-1 flex gap-1 text-slate-500">
                      <MapPin size={14} className="mt-0.5 shrink-0" />
                      <span>
                        {address.line1}
                        {address.line2 ? `, ${address.line2}` : ''}, {address.city}, {address.state} {address.pincode}
                      </span>
                    </p>
                  </>
                ) : (
                  <p className="text-amber-700">This order has no delivery address, so it cannot be packed.</p>
                )}
              </div>
            </div>

            {action && (
              <div className="flex justify-end">
                {action.waiting ? (
                  <span className="rounded-lg bg-amber-50 px-3 py-2 text-sm text-amber-700">{action.waiting}</span>
                ) : (
                  <button onClick={() => onAction(o, action)} disabled={busy} className={primaryButton}>
                    {busy ? 'Updating...' : action.label}
                  </button>
                )}
              </div>
            )}
          </article>
        )
      })}
    </div>
  )
}