import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Pencil, Sprout, Trash2 } from 'lucide-react'
import { Link } from 'react-router-dom'
import { deleteProduct, fetchMyProducts } from '../../api/farmer'
import { imageSrc } from '../../api/products'
import Alert from '../../components/Alert'
import { getErrorMessage } from '../../utils/errors'
import { formatDate, formatMoney, titleCase } from '../../utils/format'
import { cardClass, primaryButton } from '../../utils/ui'

export default function FarmerProducts() {
  const queryClient = useQueryClient()
  const [error, setError] = useState('')

  const { data: products = [], isLoading } = useQuery({ queryKey: ['my-products'], queryFn: fetchMyProducts })

  const deleteMutation = useMutation({
    mutationFn: deleteProduct,
    onSuccess: () => {
      setError('')
      queryClient.invalidateQueries({ queryKey: ['my-products'] })
      queryClient.invalidateQueries({ queryKey: ['products'] })
      queryClient.invalidateQueries({ queryKey: ['farmer-dashboard'] })
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  function onDelete(product) {
    if (window.confirm(`Remove "${product.name}" from sale?`)) deleteMutation.mutate(product.id)
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-2xl font-bold">My products</h1>
        <Link to="/farmer/products/new" className={primaryButton}>
          Add a product
        </Link>
      </div>

      <Alert>{error}</Alert>
      {isLoading && <p className="text-slate-500">Loading...</p>}

      {!isLoading && products.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          You have not added any product yet.
        </p>
      )}

      <div className="space-y-3">
        {products.map((p) => {
          const image = imageSrc(p.imageUrl)
          return (
            <article key={p.id} className={`${cardClass} flex flex-wrap items-center gap-4`}>
              <div className="flex h-16 w-16 shrink-0 items-center justify-center overflow-hidden rounded-xl bg-brand-50 text-brand-500">
                {image ? <img src={image} alt={p.name} className="h-full w-full object-cover" /> : <Sprout size={28} />}
              </div>

              <div className="min-w-40 flex-1">
                <Link to={`/products/${p.id}`} className="font-semibold hover:text-brand-700">
                  {p.name}
                </Link>
                <p className="text-sm text-slate-500">
                  {titleCase(p.category)}, {formatMoney(p.pricePerKg)} / kg
                </p>
                <p className="text-xs">
                  {p.preBooking ? (
                    <span className="text-amber-700">Pre-booking, harvest on {formatDate(p.harvestDate)}</span>
                  ) : (
                    <span className="text-green-700">Ready to sell</span>
                  )}
                  {p.expiresOn && <span className="text-slate-400"> | fresh until {formatDate(p.expiresOn)}</span>}
                </p>
              </div>

              <div className="flex gap-1">
                <Link
                  to={`/farmer/products/${p.id}/edit`}
                  className="flex items-center gap-1 rounded-lg border border-slate-300 px-3 py-2 text-sm hover:bg-slate-50"
                >
                  <Pencil size={16} /> Edit
                </Link>
                <button
                  onClick={() => onDelete(p)}
                  disabled={deleteMutation.isPending}
                  className="rounded-lg p-2 text-red-600 hover:bg-red-50"
                  title="Remove from sale"
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </article>
          )
        })}
      </div>
    </div>
  )
}