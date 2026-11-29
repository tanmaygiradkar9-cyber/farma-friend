import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'
import { inputClass } from '../utils/ui'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  // Send the user back to the page they came from (set by ProtectedRoute and the product page)
  const from = location.state?.from || '/'

  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function onSubmit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
           const loggedIn = await login(form.email, form.password)
      const home = { FARMER: '/farmer', ADMIN: '/admin' }
      navigate(from !== '/' ? from : (home[loggedIn.role] ?? '/'))
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="mx-auto mt-10 max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
      <h1 className="text-2xl font-bold text-brand-700">Welcome back</h1>
      <p className="mt-1 text-sm text-slate-500">Login to buy or sell fresh produce</p>

      <form onSubmit={onSubmit} className="mt-6 space-y-4">
        <label className="block text-sm text-slate-600">
          Email
          <input name="email" type="email" required value={form.email} onChange={onChange} className={inputClass} />
        </label>
        <label className="block text-sm text-slate-600">
          Password
          <input
            name="password"
            type="password"
            required
            value={form.password}
            onChange={onChange}
            className={inputClass}
          />
        </label>

        {error && <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}

        <button
          disabled={busy}
          className="w-full rounded-lg bg-brand-700 py-2.5 font-medium text-white hover:bg-brand-600 disabled:opacity-60"
        >
          {busy ? 'Logging in...' : 'Login'}
        </button>
      </form>

      <p className="mt-4 text-center text-sm text-slate-500">
        New here?{' '}
        <Link to="/register" className="font-medium text-brand-700">
          Create an account
        </Link>
      </p>
    </div>
  )
}