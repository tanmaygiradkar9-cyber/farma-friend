import { useQuery } from '@tanstack/react-query'
import { ArrowLeft } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import { fetchOrder, fetchOrderHistory } from '../api/orders'
import Alert from '../components/Alert'
import StatusBadge from '../components/StatusBadge'
import { getErrorMessage } from '../utils/errors'
import { formatDateTime, formatMoney } from '../utils/format'
import { cardClass } from '../utils/ui'

export default function OrderDetail() {
  const { id } = useParams()

  const { data: order, isLoading, isError, error } = useQuery({
    queryKey: ['order', id],
    queryFn: () => fetchOrder(id),
  })
  const { data: history = [] } = useQuery({
    queryKey: ['order-history', id],
    queryFn: () => fetchOrderHistory(id),
  })

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(error)}</Alert>

  const a = order.shippingAddress

  return (
    <div className="space-y-4">
      <Link to="/orders" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-brand-700">
        <ArrowLeft size={16} /> Back to orders
      </Link>

      <div className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-bold">Order #{order.id}</h1>
        <div className="flex gap-2">
          <StatusBadge value={order.status} />
          <StatusBadge value={order.paymentStatus} />
        </div>
      </div>
      <p className="text-sm text-slate-500">
        Sold by {order.farmerName}, placed on {formatDateTime(order.createdAt)}
      </p>

      <div className="grid gap-5 md:grid-cols-2">
        <section className={cardClass}>
          <h2 className="mb-3 font-semibold">Items</h2>
          <ul className="space-y-2 text-sm">
            {order.items.map((i) => (
              <li key={i.productId} className="flex justify-between">
                <span>
                  {i.productName} <span className="text-slate-500">x {i.quantityKg} kg at {formatMoney(i.priceAtPurchase)}</span>
                </span>
                <span>{formatMoney(i.lineTotal)}</span>
              </li>
            ))}
          </ul>
          <div className="mt-3 flex justify-between border-t pt-3 font-bold">
            <span>Total</span>
            <span className="text-brand-700">{formatMoney(order.totalAmount)}</span>
          </div>
        </section>

        <section className={cardClass}>
          <h2 className="mb-3 font-semibold">Delivery address</h2>
          {a ? (
            <p className="text-sm">
              {a.fullName}, {a.phone}
              <br />
              <span className="text-slate-500">
                {a.line1}
                {a.line2 ? `, ${a.line2}` : ''}, {a.city}, {a.state} {a.pincode}
              </span>
            </p>
          ) : (
            <p className="text-sm text-slate-500">No address on this order.</p>
          )}
        </section>
      </div>

      <section className={cardClass}>
        <h2 className="mb-3 font-semibold">Status history</h2>
        <ol className="space-y-2 text-sm">
          {history.map((h, index) => (
            <li key={index} className="flex items-center gap-3">
              <StatusBadge value={h.toStatus} />
              <span className="text-slate-500">{formatDateTime(h.changedAt)}</span>
            </li>
          ))}
        </ol>
      </section>
    </div>
  )
}