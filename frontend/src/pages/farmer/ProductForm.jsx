import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, ImagePlus, Sprout, Trash2 } from 'lucide-react'
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom'
import {
  addStock,
  createProduct,
  createStock,
  getStock,
  removeImage,
  updateProduct,
  uploadImage,
} from '../../api/farmer'
import { fetchProduct, imageSrc } from '../../api/products'
import Alert from '../../components/Alert'
import PriceInsight from '../../components/PriceInsight'
import { getErrorMessage } from '../../utils/errors'
import { titleCase } from '../../utils/format'
import { cardClass, inputClass, primaryButton, secondaryButton } from '../../utils/ui'

const CATEGORIES = ['VEGETABLE', 'FRUIT', 'GRAIN', 'PULSES', 'DAIRY', 'OTHER']
const MAX_IMAGE_BYTES = 2 * 1024 * 1024

// Loads the product first when editing, so the form starts with the saved values
export default function ProductForm() {
  const { id } = useParams()
  const { data: product, isLoading, isError, error } = useQuery({
    queryKey: ['product', id],
    queryFn: () => fetchProduct(id),
    enabled: Boolean(id),
  })

  if (id && isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (id && isError) return <Alert>{getErrorMessage(error)}</Alert>


  

  return <ProductFormBody key={id ?? 'new'} product={product} />
}

function ProductFormBody({ product }) {
  const navigate = useNavigate()
  const location = useLocation()
  const queryClient = useQueryClient()
  const editing = Boolean(product)

  const [form, setForm] = useState({
    name: product?.name ?? '',
    description: product?.description ?? '',
    category: product?.category ?? 'VEGETABLE',
    pricePerKg: product?.pricePerKg ?? '',
    harvestDate: product?.harvestDate ?? '',
    shelfLifeDays: product?.shelfLifeDays ?? '',
  })
  const [error, setError] = useState('')
  const [notice, setNotice] = useState(
    location.state?.created ? 'Product created. Now set your stock and add a photo.' : '',
  )

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const payload = () => ({
    name: form.name.trim(),
    description: form.description.trim() || null,
    category: form.category,
    pricePerKg: Number(form.pricePerKg),
    harvestDate: form.harvestDate || null,
    shelfLifeDays: form.shelfLifeDays === '' ? null : Number(form.shelfLifeDays),
  })

  const saveMutation = useMutation({
    mutationFn: () => (editing ? updateProduct(product.id, payload()) : createProduct(payload())),
    onSuccess: (saved) => {
      setError('')
      ;['my-products', 'products', 'farmer-dashboard'].forEach((key) =>
        queryClient.invalidateQueries({ queryKey: [key] }),
      )
      queryClient.invalidateQueries({ queryKey: ['product', String(saved.id)] })
      queryClient.invalidateQueries({ queryKey: ['insight', String(saved.id)] })

      if (editing) setNotice('Saved')
      else navigate(`/farmer/products/${saved.id}/edit`, { state: { created: true } })
    },
    onError: (err) => {
      setNotice('')
      setError(getErrorMessage(err))
    },
  })

  return (
    <div className="space-y-4">
      <Link to="/farmer/products" className="inline-flex items-center gap-1 text-sm text-slate-500 hover:text-brand-700">
        <ArrowLeft size={16} /> My products
      </Link>
      <h1 className="text-2xl font-bold">{editing ? `Edit ${product.name}` : 'Add a product'}</h1>

      <div className="grid gap-5 lg:grid-cols-[1fr_380px]">
        <form
          onSubmit={(e) => {
            e.preventDefault()
            setError('')
            setNotice('')
            saveMutation.mutate()
          }}
          className={`${cardClass} space-y-4`}
        >
          <label className="block text-sm text-slate-600">
            Name
            <input name="name" required maxLength={100} value={form.name} onChange={onChange} className={inputClass} />
          </label>

          <label className="block text-sm text-slate-600">
            Description (optional)
            <textarea
              name="description"
              rows={3}
              maxLength={255}
              value={form.description}
              onChange={onChange}
              className={inputClass}
            />
          </label>

          <div className="grid gap-4 sm:grid-cols-2">
            <label className="block text-sm text-slate-600">
              Category
              <select name="category" value={form.category} onChange={onChange} className={inputClass}>
                {CATEGORIES.map((c) => (
                  <option key={c} value={c}>
                    {titleCase(c)}
                  </option>
                ))}
              </select>
            </label>
            <label className="block text-sm text-slate-600">
              Price per kg (Rs)
              <input
                name="pricePerKg"
                type="number"
                required
                min="0.01"
                step="0.01"
                value={form.pricePerKg}
                onChange={onChange}
                className={inputClass}
                
              />
            </label>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <label className="block text-sm text-slate-600">
              Harvest date (leave empty if it is ready now)
              <input name="harvestDate" type="date" value={form.harvestDate} onChange={onChange} className={inputClass} />
            </label>



            


            <label className="block text-sm text-slate-600">
              Fresh for how many days (optional)
              <input
                name="shelfLifeDays"
                type="number"
                min="1"
                max="365"
                value={form.shelfLifeDays}
                onChange={onChange}
                className={inputClass}
              />
            </label>
          </div>

          <p className="text-xs text-slate-500">
            A future harvest date opens the product for pre-booking: buyers lock today's price before the crop is ready.
          </p>

          <Alert>{error}</Alert>
          <Alert type="success">{notice}</Alert>

          <button disabled={saveMutation.isPending} className={primaryButton}>
            {saveMutation.isPending ? 'Saving...' : editing ? 'Save changes' : 'Create product'}
          </button>
        </form>

        {editing && (
          <div className="space-y-5">
            <section className={`${cardClass} space-y-3`}>
              <h2 className="font-semibold">Price check</h2>
              <PriceInsight productId={product.id} />
            </section>
            <StockSection product={product} />
            <ImageSection product={product} />
          </div>
        )}
      </div>
    </div>
  )
}

function StockSection({ product }) {
  const queryClient = useQueryClient()
  const [quantity, setQuantity] = useState('')
  const [error, setError] = useState('')

  const { data: stock, isLoading } = useQuery({
    queryKey: ['stock-mine', String(product.id)],
    queryFn: () => getStock(product.id),
  })

  const mutation = useMutation({
    mutationFn: () => (stock ? addStock(product.id, Number(quantity)) : createStock(product.id, Number(quantity))),
    onSuccess: () => {
      setError('')
      setQuantity('')
      queryClient.invalidateQueries({ queryKey: ['stock-mine'] })
      queryClient.invalidateQueries({ queryKey: ['stock'] })
      queryClient.invalidateQueries({ queryKey: ['farmer-dashboard'] })
    },
    onError: (err) => setError(getErrorMessage(err)),
  })

  return (
    <section className={`${cardClass} space-y-3`}>
      <h2 className="font-semibold">{product.preBooking ? 'Expected quantity' : 'Stock'}</h2>

      {isLoading ? (
        <p className="text-sm text-slate-400">Loading...</p>
      ) : stock ? (
        <p className="text-3xl font-bold text-brand-700">{stock.quantityKg} kg</p>
      ) : (
        <p className="text-sm text-amber-700">No stock set yet. Buyers cannot buy this until you add some.</p>
      )}

      <form
        onSubmit={(e) => {
          e.preventDefault()
          mutation.mutate()
        }}
        className="flex gap-2"
      >
        <input
          type="number"
          min="1"
          step="1"
          required
          value={quantity}
          onChange={(e) => setQuantity(e.target.value)}
          placeholder="kg"
          className={`${inputClass} !mt-0`}
        />
        <button disabled={mutation.isPending} className={`${primaryButton} shrink-0`}>
          {stock ? 'Add' : 'Set stock'}
        </button>
      </form>
      <Alert>{error}</Alert>
    </section>
  )
}

function ImageSection({ product }) {
  const queryClient = useQueryClient()
  const [error, setError] = useState('')
  const image = imageSrc(product.imageUrl)

  const refresh = () => {
    setError('')
    queryClient.invalidateQueries({ queryKey: ['product', String(product.id)] })
    queryClient.invalidateQueries({ queryKey: ['my-products'] })
    queryClient.invalidateQueries({ queryKey: ['products'] })
  }
  const onError = (err) => setError(getErrorMessage(err))

  const uploadMutation = useMutation({ mutationFn: (file) => uploadImage(product.id, file), onSuccess: refresh, onError })
  const removeMutation = useMutation({ mutationFn: () => removeImage(product.id), onSuccess: refresh, onError })

  function onPick(e) {
    const file = e.target.files?.[0]
    e.target.value = '' // lets the same file be picked again
    if (!file) return
    // The backend checks again; this just saves a round trip
    if (!['image/jpeg', 'image/png'].includes(file.type)) return setError('Only JPEG and PNG images are allowed')
    if (file.size > MAX_IMAGE_BYTES) return setError('The image must be 2 MB or smaller')
    setError('')
    uploadMutation.mutate(file)
  }

  return (
    <section className={`${cardClass} space-y-3`}>
      <h2 className="font-semibold">Photo</h2>

      <div className="flex aspect-[4/3] items-center justify-center overflow-hidden rounded-xl bg-brand-50 text-brand-500">
        {image ? <img src={image} alt={product.name} className="h-full w-full object-cover" /> : <Sprout size={48} />}
      </div>

      <div className="flex gap-2">
        <label className={`${secondaryButton} flex flex-1 cursor-pointer items-center justify-center gap-2`}>
          <ImagePlus size={16} />
          {uploadMutation.isPending ? 'Uploading...' : image ? 'Change photo' : 'Upload photo'}
          <input type="file" accept="image/jpeg,image/png" onChange={onPick} className="hidden" />
        </label>
        {image && (
          <button
            onClick={() => removeMutation.mutate()}
            disabled={removeMutation.isPending}
            className="rounded-lg border border-slate-300 p-2 text-red-600 hover:bg-red-50"
            title="Remove photo"
          >
            <Trash2 size={18} />
          </button>
        )}
      </div>
      <p className="text-xs text-slate-400">JPEG or PNG, up to 2 MB. Location data in the photo is removed.</p>
      <Alert>{error}</Alert>
    </section>
  )
}