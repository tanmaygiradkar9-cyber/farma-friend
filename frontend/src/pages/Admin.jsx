import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Search } from 'lucide-react'
import { addMandiPrice, fetchMandiPrices, runJob } from '../api/admin'
import Alert from '../components/Alert'
import { getErrorMessage } from '../utils/errors'
import { formatDate, formatMoney } from '../utils/format'
import { cardClass, inputClass, primaryButton, secondaryButton } from '../utils/ui'

// en-CA gives a YYYY-MM-DD string in the local time zone
const todayLocal = () => new Date().toLocaleDateString('en-CA')

export default function Admin() {
  return (
    <div className="space-y-5">
      <h1 className="text-2xl font-bold">Admin</h1>
      <MandiPrices />
      <Jobs />
    </div>
  )
}

function MandiPrices() {
  const queryClient = useQueryClient()
  const [form, setForm] = useState({ cropName: '', mandiName: '', pricePerKg: '', priceDate: todayLocal() })
  const [message, setMessage] = useState(null)
  const [searchText, setSearchText] = useState('')
  const [crop, setCrop] = useState('')

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const { data: prices = [], isFetching } = useQuery({
    queryKey: ['mandi', crop],
    queryFn: () => fetchMandiPrices(crop),
    enabled: Boolean(crop),
  })

  const addMutation = useMutation({
    mutationFn: () =>
      addMandiPrice({
        cropName: form.cropName.trim(),
        mandiName: form.mandiName.trim(),
        pricePerKg: Number(form.pricePerKg),
        priceDate: form.priceDate,
      }),
    onSuccess: (saved) => {
      setMessage({ type: 'success', text: `Saved: ${saved.cropName} at ${formatMoney(saved.pricePerKg)} / kg` })
      setCrop(saved.cropName)
      setSearchText(saved.cropName)
      queryClient.invalidateQueries({ queryKey: ['mandi'] })
      // Farmers' price checks depend on these rates
      queryClient.invalidateQueries({ queryKey: ['insight'] })
    },
    onError: (err) => setMessage({ type: 'error', text: getErrorMessage(err) }),
  })

  return (
    <div className="grid gap-5 lg:grid-cols-2">
      <section className={`${cardClass} space-y-3`}>
        <h2 className="font-semibold">Add a mandi rate</h2>
        <p className="text-xs text-slate-500">
          Farmers compare their prices with this. The crop name must match the product name, for example "Tomato".
        </p>
        <form
          onSubmit={(e) => {
            e.preventDefault()
            setMessage(null)
            addMutation.mutate()
          }}
          className="space-y-3"
        >
          <div className="grid gap-3 sm:grid-cols-2">
            <label className="block text-sm text-slate-600">
              Crop
              <input name="cropName" required maxLength={100} value={form.cropName} onChange={onChange} className={inputClass} />
            </label>
            <label className="block text-sm text-slate-600">
              Mandi
              <input name="mandiName" required maxLength={100} value={form.mandiName} onChange={onChange} className={inputClass} />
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
            <label className="block text-sm text-slate-600">
              Date
              <input
                name="priceDate"
                type="date"
                required
                max={todayLocal()}
                value={form.priceDate}
                onChange={onChange}
                className={inputClass}
              />
            </label>
          </div>
          <Alert type={message?.type}>{message?.text}</Alert>
          <button disabled={addMutation.isPending} className={primaryButton}>
            {addMutation.isPending ? 'Saving...' : 'Save rate'}
          </button>
        </form>
      </section>

      <section className={`${cardClass} space-y-3`}>
        <h2 className="font-semibold">Rates for a crop</h2>
        <form
          onSubmit={(e) => {
            e.preventDefault()
            setCrop(searchText.trim())
          }}
          className="flex gap-2"
        >
          <input
            value={searchText}
            onChange={(e) => setSearchText(e.target.value)}
            placeholder="Crop name"
            className={`${inputClass} !mt-0`}
          />
          <button className={`${secondaryButton} flex items-center gap-1`}>
            <Search size={16} /> Find
          </button>
        </form>

        {isFetching && <p className="text-sm text-slate-400">Loading...</p>}
        {crop && !isFetching && prices.length === 0 && (
          <p className="text-sm text-slate-500">No rates saved for "{crop}".</p>
        )}
        {prices.length > 0 && (
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b text-left text-xs uppercase text-slate-400">
                <th className="py-2">Date</th>
                <th>Mandi</th>
                <th className="text-right">Price / kg</th>
              </tr>
            </thead>
            <tbody>
              {prices.map((p) => (
                <tr key={p.id} className="border-b last:border-0">
                  <td className="py-2">{formatDate(p.priceDate)}</td>
                  <td>{p.mandiName}</td>
                  <td className="text-right font-medium">{formatMoney(p.pricePerKg)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}

function Jobs() {
  const [asOf, setAsOf] = useState('')
  const [result, setResult] = useState(null)

  const mutation = useMutation({
    mutationFn: (job) => runJob(job, asOf),
    onSuccess: (data) => setResult({ type: 'success', text: `${data.job}: ${data.processed} processed (as of ${data.asOf})` }),
    onError: (err) => setResult({ type: 'error', text: getErrorMessage(err) }),
  })

  return (
    <section className={`${cardClass} space-y-3`}>
      <h2 className="font-semibold">Nightly jobs</h2>
      <p className="text-xs text-slate-500">
        These run by themselves every night. Run them here to see the result now. A date in the future shows what
        would happen then, so use it with care.
      </p>

      <label className="block max-w-xs text-sm text-slate-600">
        As of date (empty means today)
        <input type="date" value={asOf} onChange={(e) => setAsOf(e.target.value)} className={inputClass} />
      </label>

      <div className="flex flex-wrap gap-2">
        <button onClick={() => mutation.mutate('convert-prebookings')} disabled={mutation.isPending} className={primaryButton}>
          Convert due pre-bookings
        </button>
        <button onClick={() => mutation.mutate('expire-products')} disabled={mutation.isPending} className={secondaryButton}>
          Take expired products off sale
        </button>
      </div>

      <Alert type={result?.type}>{result?.text}</Alert>
    </section>
  )
}