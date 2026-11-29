import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { CheckCircle2 } from 'lucide-react'
import { Link, useParams } from 'react-router-dom'
import { fetchMyOrders, payCheckout } from '../api/orders'
import Alert from '../components/Alert'
import { getErrorMessage } from '../utils/errors'
import { formatMoney } from '../utils/format'
import { cardClass, inputClass, primaryButton } from '../utils/ui'

const METHODS = [
  { value: 'UPI', label: 'UPI' },
  { value: 'CARD', label: 'Card' },
  { value: 'NET_BANKING', label: 'Net banking' },
]

export default function Pay() {
  const { checkoutId } = useParams()
  const queryClient = useQueryClient()
  const [method, setMethod] = useState('UPI')
  const [simulateFailure, setSimulateFailure] = useState(false)
  const [result, setResult] = useState(null)

  const { data: orders = [], isLoading } = useQuery({ queryKey: ['orders'], queryFn: fetchMyOrders })

  // Only unpaid orders of this checkout that are not cancelled need money
  const payable = orders.filter(
    (o) => o.checkoutId === checkoutId && o.paymentStatus === 'PENDING' && o.status !== 'CANCELLED',
  )
  const total = payable.reduce((sum, o) => sum + Number(o.totalAmount), 0)

  const payMutation = useMutation({
    mutationFn: () => payCheckout(checkoutId, method, simulateFailure),
    onSuccess: (data) => {
      setResult(data)
      if (data.status === 'SUCCESS') queryClient.invalidateQueries({ queryKey: ['orders'] })
    },
    onError: (err) => setResult({ status: 'ERROR', message: getErrorMessage(err) }),
  })

  if (result?.status === 'SUCCESS') {
    return (
      <div className={`${cardClass} mx-auto mt-10 max-w-md space-y-3 text-center`}>
        <CheckCircle2 size={48} className="mx-auto text-brand-600" />
        <h1 className="text-2xl font-bold text-brand-700">Payment successful</h1>
        <p className="text-slate-600">{formatMoney(result.amount)} paid</p>
        <p className="text-xs text-slate-400">Reference: {result.reference}</p>
        <Link to="/orders" className={`${primaryButton} inline-block`}>
          View my orders
        </Link>
      </div>
    )
  }

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>

  if (payable.length === 0) {
    return (
      <div className="py-20 text-center">
        <p className="text-slate-500">Nothing to pay for this checkout.</p>
        <Link to="/orders" className="mt-3 inline-block font-medium text-brand-700">
          Go to my orders
        </Link>
      </div>
    )
  }

  return (
    <div className={`${cardClass} mx-auto mt-6 max-w-md space-y-4`}>
      <h1 className="text-2xl font-bold">Pay for your order</h1>
      <p className="text-3xl font-bold text-brand-700">{formatMoney(total)}</p>
      <p className="text-xs text-slate-500">{payable.length} order(s) in this checkout</p>

      <div className="space-y-2">
        {METHODS.map((m) => (
          <label
            key={m.value}
            className={`flex cursor-pointer items-center gap-3 rounded-xl border p-3 text-sm ${
              method === m.value ? 'border-brand-700 bg-brand-50' : 'border-slate-200'
            }`}
          >
            <input type="radio" name="method" checked={method === m.value} onChange={() => setMethod(m.value)} />
            {m.label}
          </label>
        ))}
      </div>

      <label className="flex items-center gap-2 text-xs text-slate-500">
        <input type="checkbox" checked={simulateFailure} onChange={(e) => setSimulateFailure(e.target.checked)} />
        Demo mode: simulate a failed payment (no real money is used here)
      </label>

      {result?.status === 'FAILED' && <Alert>Payment failed. No money was taken. You can try again.</Alert>}
      {result?.status === 'ERROR' && <Alert>{result.message}</Alert>}

      <button onClick={() => payMutation.mutate()} disabled={payMutation.isPending} className={`${primaryButton} w-full`}>
        {payMutation.isPending ? 'Processing...' : `Pay ${formatMoney(total)}`}
      </button>
      <Link to="/orders" className="block text-center text-sm text-slate-500">
        Pay later
      </Link>
    </div>
  )
}