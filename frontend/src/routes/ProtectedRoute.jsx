import { Navigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function ProtectedRoute({ roles, children }) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) return <p className="py-20 text-center text-slate-500">Loading...</p>
  // Remember where the user wanted to go, so login can send them back
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (roles && !roles.includes(user.role)) {
    return <p className="py-20 text-center text-slate-500">You do not have access to this page.</p>
  }
  return children
}