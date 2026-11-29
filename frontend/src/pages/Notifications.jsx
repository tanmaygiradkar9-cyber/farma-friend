import { useState } from 'react'
import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { CheckCheck } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { fetchNotifications, markAllSeen, markSeen } from '../api/notifications'
import Alert from '../components/Alert'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'
import { formatDateTime } from '../utils/format'
import { cardClass, secondaryButton } from '../utils/ui'

export default function Notifications() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [page, setPage] = useState(0)

  const { data, isLoading, isError, error } = useQuery({
    queryKey: ['notifications', page],
    queryFn: () => fetchNotifications(page),
    placeholderData: keepPreviousData,
  })

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ['notifications'] })
    queryClient.invalidateQueries({ queryKey: ['unread'] })
  }
  const seenMutation = useMutation({ mutationFn: markSeen, onSuccess: refresh })
  const allMutation = useMutation({ mutationFn: markAllSeen, onSuccess: refresh })

  // A notification opens the place it is about
  function open(n) {
    if (!n.seen) seenMutation.mutate(n.id)
    if (!n.orderId) return
    navigate(user.role === 'FARMER' ? '/farmer/orders' : `/orders/${n.orderId}`)
  }

  if (isLoading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  if (isError) return <Alert>{getErrorMessage(error)}</Alert>

  return (
    <div className="mx-auto max-w-2xl space-y-4">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Notifications</h1>
        <button
          onClick={() => allMutation.mutate()}
          disabled={allMutation.isPending}
          className={`${secondaryButton} flex items-center gap-1.5`}
        >
          <CheckCheck size={16} /> Mark all as read
        </button>
      </div>

      {data.content.length === 0 && (
        <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
          Nothing here yet. You will be told when an order is placed, paid or updated.
        </p>
      )}

      <div className="space-y-2">
        {data.content.map((n) => (
          <button
            key={n.id}
            onClick={() => open(n)}
            className={`${cardClass} flex w-full items-start gap-3 text-left transition hover:shadow-md ${
              n.seen ? '' : 'border-brand-200 bg-brand-50/60'
            }`}
          >
            <span className={`mt-1.5 h-2.5 w-2.5 shrink-0 rounded-full ${n.seen ? 'bg-slate-200' : 'bg-brand-600'}`} />
            <span className="flex-1">
              <span className={`block text-sm ${n.seen ? 'text-slate-600' : 'font-semibold'}`}>{n.message}</span>
              <span className="text-xs text-slate-400">{formatDateTime(n.createdAt)}</span>
            </span>
          </button>
        ))}
      </div>

      {data.totalPages > 1 && (
        <div className="flex items-center justify-center gap-3">
          <button onClick={() => setPage(page - 1)} disabled={page === 0} className={secondaryButton}>
            Newer
          </button>
          <span className="text-sm text-slate-500">
            Page {data.page + 1} of {data.totalPages}
          </span>
          <button onClick={() => setPage(page + 1)} disabled={data.last} className={secondaryButton}>
            Older
          </button>
        </div>
      )}
    </div>
  )
}