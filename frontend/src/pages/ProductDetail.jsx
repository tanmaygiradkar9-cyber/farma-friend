import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, MapPin, Sprout } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import { fetchAddresses } from '../api/addresses'
import { addToCart } from '../api/cart'
import { prebook } from '../api/orders'
import { fetchProduct, fetchStock, imageSrc } from '../api/products'
import Alert from '../components/Alert'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'
import { formatDate, formatMoney, titleCase } from '../utils/format'
import { cardClass, inputClass, primaryButton } from '../utils/ui'

export default function ProductDetail() {
  const { id } = useParams()
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const isBuyer = user?.role === 'BUYER'

  const [quantity, setQuantity] = useState(1)
  const [chosenAddress, setChosenAddress] = useState('')
  const [message, setMessage] = useState(null)

  const { data: product, isLoading, isError, error } = useQuery({
    queryKey: ['product', id],
    queryFn: () => fetchProduct(id),
  })
  const { data: stock } = useQuery({
    queryKey: ['stock', id],
    queryFn: () => fetchStock(id),
    enabled: Boolean(user),
    retry: false,
  })
  const { data: addresses = [] } = useQuery({
    queryKey: ['addresses'],
    queryFn: fetchAddresses,
    enabled: isBuyer,
  })

  // The default address is preselected until the buyer picks another one
  const addressId = chosenAddress || addresses.find((a) => a.defaultAddress)?.id || ''

  const success = (text) => setMessage({ type: 'success', text })
  const failure = (err) => setMessage({ type: 'error', text: getErrorMessage(err) })

  const cartMutation = useMutation({
    mutationFn: () => addToCart(product.id, Number(quantity)),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      success('Added to your cart')
    },
    onError: failure,
  })

  const prebookMutation = useMutation({
    mutationFn: () =>
      prebook({ productId: product.id, quantityKg: Number(quantity), addressId: Number(addressId) }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['stock', id] })
      success('Pre-booking confirmed. The price is locked for you.')
    },
    onError: failure,
  })

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(error)}</Alert>

  const image = imageSrc(product.imageUrl)
  const validQuantity = Number.isInteger(Number(quantity)) && Number(quantity) >= 1

  return (
    <div className="space-y-4">
      <Link to="/" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-brand-700">
        <ArrowLeft size={16} /> Back to marketplace
      </Link>

      <div className="grid gap-6 md:grid-cols-2">
        <div className="aspect-[4/3] overflow-hidden rounded-2xl bg-brand-50">
          {image ? (
            <img src={image} alt={product.name} className="h-full w-full object-cover" />
          ) : (
            <div className="flex h-full items-center justify-center text-brand-500">
              <Sprout size={72} />
            </div>
          )}
        </div>

        <div className="space-y-4">
          <div>
            <span className="rounded-full bg-brand-50 px-2.5 py-0.5 text-xs text-brand-700">
              {titleCase(product.category)}
            </span>
            <h1 className="mt-2 text-3xl font-bold">{product.name}</h1>
            <p className="mt-1 text-2xl font-bold text-brand-700">
              {formatMoney(product.pricePerKg)} <span className="text-base font-normal text-slate-500">/ kg</span>
            </p>
          </div>

          <p className="flex items-center gap-1.5 text-sm text-slate-600">
            <MapPin size={16} /> By {product.farmerName}
            {product.farmerCity ? `, ${product.farmerCity}` : ''}
            {product.farmerState ? `, ${product.farmerState}` : ''}
          </p>

          {product.description && <p className="text-slate-600">{product.description}</p>}

          <div className="space-y-1 text-sm">
            {product.preBooking && (
              <p className="text-amber-700">Harvest on {formatDate(product.harvestDate)}. Open for pre-booking.</p>
            )}
            {!product.preBooking && product.expiresOn && (
              <p className="text-slate-500">Fresh until {formatDate(product.expiresOn)}</p>
            )}
            {stock && (
              <p className="font-medium text-slate-700">
                {stock.quantityKg} kg {product.preBooking ? 'expected' : 'available'}
              </p>
            )}
          </div>

          <section className={`${cardClass} space-y-3`}>
            {!user && (
              <Link
                to="/login"
                state={{ from: `/products/${product.id}` }}
                className={`${primaryButton} block text-center`}
              >
                Login to buy
              </Link>
            )}

            {user && !isBuyer && (
              <p className="text-sm text-slate-500">Log in with a buyer account to purchase.</p>
            )}

            {isBuyer && (
              <>
                <label className="block text-sm text-slate-600">
                  Quantity (kg)
                  <input
                    type="number"
                    min="1"
                    step="1"
                    value={quantity}
                    onChange={(e) => setQuantity(e.target.value)}
                    className={inputClass}
                  />
                </label>

                {product.preBooking && (
                  <>
                    <label className="block text-sm text-slate-600">
                      Deliver to
                      {addresses.length === 0 ? (
                        <span className="mt-1 block text-sm">
                          <Link to="/addresses" className="font-medium text-brand-700">
                            Add a delivery address first
                          </Link>
                        </span>
                      ) : (
                        <select
                          value={addressId}
                          onChange={(e) => setChosenAddress(e.target.value)}
                          className={inputClass}
                        >
                          {addresses.map((a) => (
                            <option key={a.id} value={a.id}>
                              {a.label ? `${a.label}: ` : ''}
                              {a.line1}, {a.city}
                            </option>
                          ))}
                        </select>
                      )}
                    </label>
                    <p className="text-xs text-slate-500">
                      Your price is locked at {formatMoney(product.pricePerKg)} / kg, even if the farmer changes it later.
                    </p>
                    <button
                      onClick={() => prebookMutation.mutate()}
                      disabled={!validQuantity || !addressId || prebookMutation.isPending}
                      className={`${primaryButton} w-full`}
                    >
                      {prebookMutation.isPending ? 'Booking...' : 'Pre-book now'}
                    </button>
                  </>
                )}

                {!product.preBooking && (
                  <button
                    onClick={() => cartMutation.mutate()}
                    disabled={!validQuantity || cartMutation.isPending}
                    className={`${primaryButton} w-full`}
                  >
                    {cartMutation.isPending ? 'Adding...' : 'Add to cart'}
                  </button>
                )}

                <Alert type={message?.type}>{message?.text}</Alert>
              </>
            )}
          </section>
        </div>
      </div>
    </div>
  )
}