import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Link, useNavigate } from 'react-router-dom'
import { fetchAddresses } from '../api/addresses'
import { fetchCart } from '../api/cart'
import { placeOrder } from '../api/orders'
import Alert from '../components/Alert'
import { getErrorMessage } from '../utils/errors'
import { formatMoney } from '../utils/format'
import { cardClass, primaryButton } from '../utils/ui'

export default function Checkout() {
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [chosen, setChosen] = useState('')
  const [error, setError] = useState('')

  const { data: cart, isLoading: cartLoading } = useQuery({ queryKey: ['cart'], queryFn: fetchCart })
  const { data: addresses = [], isLoading: addressLoading } = useQuery({
    queryKey: ['addresses'],
    queryFn: fetchAddresses,
  })

  const addressId = chosen || addresses.find((a) => a.defaultAddress)?.id || ''

  const orderMutation = useMutation({
    mutationFn: () => placeOrder(Number(addressId)),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      queryClient.invalidateQueries({ queryKey: ['orders'] })
      navigate(`/pay/${data.checkoutId}`)
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  if (cartLoading || addressLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>

  if (cart.items.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="text-slate-500">Your cart is empty.</p>
        <Link to="/" className="mt-3 inline-block font-medium text-brand-700">
          Browse the marketplace
        </Link>
      </div>
    )
  }

  return (
    <div className="grid gap-6 lg:grid-cols-[1fr_340px]">
      <section className="space-y-4">
        <h1 className="text-2xl font-bold">Checkout</h1>

        <div className={cardClass}>
          <h2 className="mb-3 font-semibold">Delivery address</h2>
          {addresses.length === 0 ? (
            <p className="text-sm">
              You have no saved address.{' '}
              <Link to="/addresses" className="font-medium text-brand-700">
                Add one
              </Link>
            </p>
          ) : (
            <div className="space-y-2">
              {addresses.map((a) => (
                <label
                  key={a.id}
                  className={`flex cursor-pointer gap-3 rounded-xl border p-3 text-sm ${
                    Number(addressId) === a.id ? 'border-brand-700 bg-brand-50' : 'border-slate-200'
                  }`}
                >
                  <input
                    type="radio"
                    name="address"
                    checked={Number(addressId) === a.id}
                    onChange={() => setChosen(a.id)}
                  />
                  <span>
                    <b>{a.label || 'Address'}</b> ({a.fullName}, {a.phone})
                    <br />
                    <span className="text-slate-500">
                      {a.line1}
                      {a.line2 ? `, ${a.line2}` : ''}, {a.city}, {a.state} {a.pincode}
                    </span>
                  </span>
                </label>
              ))}
              <Link to="/addresses" className="inline-block text-sm font-medium text-brand-700">
                Manage addresses
              </Link>
            </div>
          )}
        </div>

        <div className={cardClass}>
          <h2 className="mb-3 font-semibold">Items</h2>
          <ul className="space-y-1 text-sm">
            {cart.items.map((item) => (
              <li key={item.productId} className="flex justify-between">
                <span>
                  {item.productName} x {item.quantityKg} kg
                </span>
                <span>{formatMoney(item.lineTotal)}</span>
              </li>
            ))}
          </ul>
          <p className="mt-3 text-xs text-slate-500">
            Items from different farmers become separate orders, so each farmer ships their own part.
          </p>
        </div>
      </section>

      <aside className={`${cardClass} h-fit space-y-3`}>
        <div className="flex justify-between text-lg font-bold">
          <span>Total</span>
          <span className="text-brand-700">{formatMoney(cart.totalAmount)}</span>
        </div>
        <Alert>{error}</Alert>
        <button
          onClick={() => {
            setError('')
            orderMutation.mutate()
          }}
          disabled={!addressId || orderMutation.isPending}
          className={`${primaryButton} w-full`}
        >
          {orderMutation.isPending ? 'Placing order...' : 'Place order'}
        </button>
      </aside>
    </div>
  )
}