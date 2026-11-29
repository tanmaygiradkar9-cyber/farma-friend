import { titleCase } from '../utils/format'

const COLORS = {
  PLACED: 'bg-blue-50 text-blue-700',
  PACKED: 'bg-amber-50 text-amber-700',
  SHIPPED: 'bg-indigo-50 text-indigo-700',
  DELIVERED: 'bg-green-50 text-green-700',
  CANCELLED: 'bg-red-50 text-red-700',
  PENDING: 'bg-amber-50 text-amber-700',
  PAID: 'bg-green-50 text-green-700',
  REFUNDED: 'bg-slate-100 text-slate-600',
  BOOKED: 'bg-amber-50 text-amber-700',
  CONVERTED: 'bg-green-50 text-green-700',
}

export default function StatusBadge({ value }) {
  return (
    <span className={`rounded-full px-2.5 py-0.5 text-xs font-medium ${COLORS[value] ?? 'bg-slate-100'}`}>
      {titleCase(value)}
    </span>
  )
}