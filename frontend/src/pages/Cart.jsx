import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Minus, Plus, Trash2 } from 'lucide-react'
import { Link } from 'react-router-dom'
import { fetchCart, removeCartItem, updateCartItem } from '../api/cart'
import Alert from '../components/Alert'
import { getErrorMessage } from '../utils/errors'
import { formatMoney } from '../utils/format'
import { cardClass, primaryButton } from '../utils/ui'

export default function Cart() {
  const queryClient = useQueryClient()
  const [error, setError] = useState('')

  const { data: cart, isLoading, isError, error: loadError } = useQuery({
    queryKey: ['cart'],
    queryFn: fetchCart,
  })

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['cart'] })
  const onSuccess = () => {
    setError('')
    refresh()
  }
  const onError = (err) => setError(getErrorMessage(err))

  const updateMutation = useMutation({
    mutationFn: ({ productId, quantityKg }) => updateCartItem(productId, quantityKg),
    onSuccess,
    onError,
  })
  const removeMutation = useMutation({ mutationFn: removeCartItem, onSuccess, onError })

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(loadError)}</Alert>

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
    <div className="grid gap-6 lg:grid-cols-[1fr_320px]">
      <section className="space-y-3">
        <h1 className="text-2xl font-bold">Your cart</h1>
        <Alert>{error}</Alert>

        {cart.items.map((item) => (
          <article key={item.productId} className={`${cardClass} flex items-center justify-between gap-4`}>
            <div>
              <Link to={`/products/${item.productId}`} className="font-semibold hover:text-brand-700">
                {item.productName}
              </Link>
              <p className="text-sm text-slate-500">{formatMoney(item.pricePerKg)} / kg</p>
            </div>

            <div className="flex items-center gap-2">
              <button
                onClick={() =>
                  updateMutation.mutate({ productId: item.productId, quantityKg: item.quantityKg - 1 })
                }
                disabled={item.quantityKg <= 1 || updateMutation.isPending}
                className="rounded-lg border border-slate-300 p-1.5 disabled:opacity-40"
              >
                <Minus size={14} />
              </button>
              <span className="w-12 text-center text-sm font-medium">{item.quantityKg} kg</span>
              <button
                onClick={() =>
                  updateMutation.mutate({ productId: item.productId, quantityKg: item.quantityKg + 1 })
                }
                disabled={updateMutation.isPending}
                className="rounded-lg border border-slate-300 p-1.5 disabled:opacity-40"
              >
                <Plus size={14} />
              </button>
            </div>

            <div className="flex items-center gap-3">
              <span className="w-24 text-right font-semibold">{formatMoney(item.lineTotal)}</span>
              <button
                onClick={() => removeMutation.mutate(item.productId)}
                className="rounded-lg p-1.5 text-red-600 hover:bg-red-50"
                aria-label="Remove"
              >
                <Trash2 size={18} />
              </button>
            </div>
          </article>
        ))}
      </section>

      <aside className={`${cardClass} h-fit space-y-3`}>
        <h2 className="font-semibold">Summary</h2>
        <div className="flex justify-between text-sm text-slate-600">
          <span>{cart.items.length} item(s)</span>
          <span>{formatMoney(cart.totalAmount)}</span>
        </div>
        <div className="flex justify-between border-t pt-3 text-lg font-bold">
          <span>Total</span>
          <span className="text-brand-700">{formatMoney(cart.totalAmount)}</span>
        </div>
        <Link to="/checkout" className={`${primaryButton} block text-center`}>
          Proceed to checkout
        </Link>
      </aside>
    </div>
  )
}