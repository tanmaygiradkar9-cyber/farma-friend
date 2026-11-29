import { Sprout } from 'lucide-react'
import { Link } from 'react-router-dom'
import { imageSrc } from '../api/products'
import { formatDate, formatMoney, titleCase } from '../utils/format'

export default function ProductCard({ product }) {
  const image = imageSrc(product.imageUrl)

  return (
    <Link to={`/products/${product.id}`} className="block">
      <article className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm transition hover:shadow-md">
        <div className="relative aspect-[4/3] bg-brand-50">
          {image ? (
            <img src={image} alt={product.name} loading="lazy" className="h-full w-full object-cover" />
          ) : (
            <div className="flex h-full items-center justify-center text-brand-500">
              <Sprout size={44} />
            </div>
          )}
          {product.preBooking && (
            <span className="absolute left-3 top-3 rounded-full bg-amber-100 px-2.5 py-1 text-xs font-medium text-amber-800">
              Pre-book
            </span>
          )}
        </div>

        <div className="space-y-2 p-4">
          <div className="flex items-start justify-between gap-2">
            <h3 className="font-semibold leading-tight">{product.name}</h3>
            <span className="shrink-0 rounded-full bg-brand-50 px-2 py-0.5 text-xs text-brand-700">
              {titleCase(product.category)}
            </span>
          </div>

          <p className="text-lg font-bold text-brand-700">
            {formatMoney(product.pricePerKg)} <span className="text-sm font-normal text-slate-500">/ kg</span>
          </p>

          <p className="text-sm text-slate-500">
            By {product.farmerName}
            {product.farmerCity ? `, ${product.farmerCity}` : ''}
          </p>

          {product.preBooking && (
            <p className="text-xs text-amber-700">Harvest on {formatDate(product.harvestDate)}</p>
          )}
          {!product.preBooking && product.expiresOn && (
            <p className="text-xs text-slate-500">Fresh until {formatDate(product.expiresOn)}</p>
          )}
        </div>
      </article>
    </Link>
  )
}