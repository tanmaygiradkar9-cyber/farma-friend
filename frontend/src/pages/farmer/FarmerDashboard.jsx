import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { fetchDashboard, fetchMyProducts } from '../../api/farmer'
import Alert from '../../components/Alert'
import PriceInsight from '../../components/PriceInsight'
import StatusBadge from '../../components/StatusBadge'
import { useAuth } from '../../context/AuthContext'
import { getErrorMessage } from '../../utils/errors'
import { formatDate, formatMoney } from '../../utils/format'
import { cardClass, inputClass, primaryButton } from '../../utils/ui'

export default function FarmerDashboard() {
  const { user } = useAuth()
  const [picked, setPicked] = useState('')

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['farmer-dashboard'],
    queryFn: fetchDashboard,
  })
  const { data: products = [] } = useQuery({ queryKey: ['my-products'], queryFn: fetchMyProducts })

  // The first product is checked until the farmer picks another one
  const checkedId = picked || products[0]?.id || ''

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(error)}</Alert>

  const today = new Date().toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long' })
  const maxRevenue = Math.max(1, ...data.topProducts.map((p) => Number(p.revenue)))

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold">Hello, {user.name}</h1>
        <Link to="/farmer/products/new" className={primaryButton}>
          Add a product
        </Link>
      </div>

      {/* Row 1: today and money */}
      <div className="grid gap-5 md:grid-cols-3">
                <Link
          to="/farmer/orders"
          className={`${cardClass} flex flex-col items-center justify-center text-center transition hover:shadow-md`}
        >
          <p className="text-sm font-semibold text-slate-700">Today</p>
          <p className="text-xs text-slate-500">{today}</p>
          <p className="mt-3 text-5xl font-bold text-brand-700">{data.pendingOrders}</p>
          <p className="text-sm text-slate-500">orders waiting for you</p>
        </Link>

        <section className={cardClass}>
          <p className="text-sm text-slate-500">Earned (delivered orders)</p>
          <p className="mt-2 text-3xl font-bold text-brand-700">{formatMoney(data.earned)}</p>
        </section>

        <section className={cardClass}>
          <p className="text-sm text-slate-500">On its way (placed, packed, shipped)</p>
          <p className="mt-2 text-3xl font-bold text-amber-600">{formatMoney(data.expected)}</p>
        </section>
      </div>

      {/* Row 2: price check and orders by status */}
      <div className="grid gap-5 lg:grid-cols-2">
        <section className={`${cardClass} space-y-3`}>
          <h2 className="font-semibold">Is your price fair?</h2>
          {products.length === 0 ? (
            <p className="text-sm text-slate-500">You have no products yet.</p>
          ) : (
            <>
              <select value={checkedId} onChange={(e) => setPicked(e.target.value)} className={inputClass}>
                {products.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.name} ({formatMoney(p.pricePerKg)} / kg)
                  </option>
                ))}
              </select>
              <PriceInsight productId={checkedId} />
            </>
          )}
        </section>

        <section className={cardClass}>
          <h2 className="mb-3 font-semibold">Orders by status</h2>
          <ul className="space-y-2">
            {Object.entries(data.ordersByStatus).map(([status, count]) => (
              <li key={status} className="flex items-center justify-between text-sm">
                <StatusBadge value={status} />
                <span className="font-semibold">{count}</span>
              </li>
            ))}
          </ul>
        </section>
      </div>

      {/* Row 3: top products and pre-booking demand */}
      <div className="grid gap-5 lg:grid-cols-2">
        <section className={cardClass}>
          <h2 className="mb-3 font-semibold">Top products</h2>
          {data.topProducts.length === 0 ? (
            <p className="text-sm text-slate-500">No sales yet.</p>
          ) : (
            <ul className="space-y-3">
              {data.topProducts.map((p) => (
                <li key={p.productId} className="text-sm">
                  <div className="flex justify-between">
                    <span className="font-medium">{p.productName}</span>
                    <span className="text-slate-500">
                      {p.soldKg} kg, {formatMoney(p.revenue)}
                    </span>
                  </div>
                  <div className="mt-1 h-2 rounded-full bg-slate-100">
                    <div
                      className="h-2 rounded-full bg-brand-500"
                      style={{ width: `${(Number(p.revenue) / maxRevenue) * 100}%` }}
                    />
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className={cardClass}>
                    <div className="mb-3 flex items-center justify-between">
            <h2 className="font-semibold">Pre-booking demand</h2>
            <Link to="/farmer/prebookings" className="text-sm font-medium text-brand-700">
              Manage
            </Link>
          </div>
          {data.preBookingDemand.length === 0 ? (
            <p className="text-sm text-slate-500">No open pre-bookings.</p>
          ) : (
            <ul className="space-y-2 text-sm">
              {data.preBookingDemand.map((d) => (
                <li key={d.productId} className="flex items-center justify-between rounded-xl bg-amber-50 p-3">
                  <div>
                    <Link to={`/farmer/products/${d.productId}/edit`} className="font-medium hover:text-brand-700">
                      {d.productName}
                    </Link>
                    <p className="text-xs text-slate-500">Harvest on {formatDate(d.harvestDate)}</p>
                  </div>
                  <p className="text-right">
                    <b>{d.bookedKg} kg</b>
                    <br />
                    <span className="text-xs text-slate-500">{d.bookings} booking(s)</span>
                  </p>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>

      {/* Row 4: low stock */}
      <section className={cardClass}>
        <h2 className="mb-3 font-semibold">Running low</h2>
        {data.lowStock.length === 0 ? (
          <p className="text-sm text-slate-500">No product is running low.</p>
        ) : (
          <ul className="grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
            {data.lowStock.map((s) => (
              <li key={s.productId} className="flex justify-between rounded-xl bg-red-50 p-3 text-sm">
                <Link to={`/farmer/products/${s.productId}/edit`} className="font-medium hover:underline">
                  {s.productName}
                </Link>
                <span className="text-red-700">{s.availableKg} kg left</span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}