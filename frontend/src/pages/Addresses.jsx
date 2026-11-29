import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Pencil, Star, Trash2 } from 'lucide-react'
import {
  createAddress,
  deleteAddress,
  fetchAddresses,
  makeDefaultAddress,
  updateAddress,
} from '../api/addresses'
import Alert from '../components/Alert'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'
import { cardClass, inputClass, primaryButton, secondaryButton } from '../utils/ui'

const EMPTY = { label: '', fullName: '', phone: '', line1: '', line2: '', city: '', state: '', pincode: '' }

export default function Addresses() {
  const { user } = useAuth()
  const queryClient = useQueryClient()
  const [form, setForm] = useState({ ...EMPTY, fullName: user.name })
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const { data: addresses = [], isLoading } = useQuery({ queryKey: ['addresses'], queryFn: fetchAddresses })

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['addresses'] })
  const onError = (err) => setError(getErrorMessage(err))

  function resetForm() {
    setForm({ ...EMPTY, fullName: user.name })
    setEditingId(null)
  }

  const saveMutation = useMutation({
    mutationFn: () => (editingId ? updateAddress(editingId, form) : createAddress(form)),
    onSuccess: () => {
      setError('')
      resetForm()
      refresh()
    },
    onError,
  })
  const defaultMutation = useMutation({ mutationFn: makeDefaultAddress, onSuccess: refresh, onError })
  const deleteMutation = useMutation({ mutationFn: deleteAddress, onSuccess: refresh, onError })

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  function startEdit(address) {
    setEditingId(address.id)
    setForm({
      label: address.label ?? '',
      fullName: address.fullName,
      phone: address.phone,
      line1: address.line1,
      line2: address.line2 ?? '',
      city: address.city,
      state: address.state,
      pincode: address.pincode,
    })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  function onDelete(address) {
    if (window.confirm('Delete this address?')) deleteMutation.mutate(address.id)
  }

  return (
    <div className="grid gap-6 lg:grid-cols-[1fr_380px]">
      <section className="space-y-3">
        <h1 className="text-2xl font-bold">Delivery addresses</h1>
        {isLoading && <p className="text-slate-500">Loading...</p>}
        {!isLoading && addresses.length === 0 && (
          <p className="rounded-2xl border border-dashed border-slate-300 p-8 text-center text-slate-500">
            No saved addresses yet. Add your first one.
          </p>
        )}

        {addresses.map((a) => (
          <article key={a.id} className={`${cardClass} flex justify-between gap-4`}>
            <div className="text-sm">
              <p className="font-semibold">
                {a.label || 'Address'}
                {a.defaultAddress && (
                  <span className="ml-2 rounded-full bg-brand-50 px-2 py-0.5 text-xs text-brand-700">Default</span>
                )}
              </p>
              <p className="mt-1">{a.fullName}, {a.phone}</p>
              <p className="text-slate-500">
                {a.line1}
                {a.line2 ? `, ${a.line2}` : ''}, {a.city}, {a.state} {a.pincode}
              </p>
            </div>
            <div className="flex shrink-0 items-start gap-1">
              {!a.defaultAddress && (
                <button
                  onClick={() => defaultMutation.mutate(a.id)}
                  className="rounded-lg p-2 text-slate-500 hover:bg-slate-100"
                  title="Make default"
                >
                  <Star size={18} />
                </button>
              )}
              <button onClick={() => startEdit(a)} className="rounded-lg p-2 text-slate-500 hover:bg-slate-100" title="Edit">
                <Pencil size={18} />
              </button>
              <button onClick={() => onDelete(a)} className="rounded-lg p-2 text-red-600 hover:bg-red-50" title="Delete">
                <Trash2 size={18} />
              </button>
            </div>
          </article>
        ))}
      </section>

      <section className={`${cardClass} h-fit`}>
        <h2 className="mb-3 font-semibold">{editingId ? 'Edit address' : 'Add a new address'}</h2>
        <form
          onSubmit={(e) => {
            e.preventDefault()
            setError('')
            saveMutation.mutate()
          }}
          className="space-y-3"
        >
          <label className="block text-sm text-slate-600">
            Label (optional)
            <input name="label" value={form.label} onChange={onChange} placeholder="Home, Office..." className={inputClass} />
          </label>
          <label className="block text-sm text-slate-600">
            Full name
            <input name="fullName" required value={form.fullName} onChange={onChange} className={inputClass} />
          </label>
          <label className="block text-sm text-slate-600">
            Mobile number
            <input name="phone" required value={form.phone} onChange={onChange} placeholder="10 digits" className={inputClass} />
          </label>
          <label className="block text-sm text-slate-600">
            Address line 1
            <input name="line1" required value={form.line1} onChange={onChange} className={inputClass} />
          </label>
          <label className="block text-sm text-slate-600">
            Address line 2 (optional)
            <input name="line2" value={form.line2} onChange={onChange} className={inputClass} />
          </label>
          <div className="grid grid-cols-2 gap-3">
            <label className="block text-sm text-slate-600">
              City
              <input name="city" required value={form.city} onChange={onChange} className={inputClass} />
            </label>
            <label className="block text-sm text-slate-600">
              State
              <input name="state" required value={form.state} onChange={onChange} className={inputClass} />
            </label>
          </div>
          <label className="block text-sm text-slate-600">
            Pincode
            <input name="pincode" required value={form.pincode} onChange={onChange} placeholder="6 digits" className={inputClass} />
          </label>

          <Alert>{error}</Alert>

          <div className="flex gap-2">
            <button disabled={saveMutation.isPending} className={`${primaryButton} flex-1`}>
              {saveMutation.isPending ? 'Saving...' : editingId ? 'Update address' : 'Save address'}
            </button>
            {editingId && (
              <button type="button" onClick={resetForm} className={secondaryButton}>
                Cancel
              </button>
            )}
          </div>
        </form>
      </section>
    </div>
  )
}