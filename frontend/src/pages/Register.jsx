import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import * as authApi from '../api/auth'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'

export default function Register() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'BUYER' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  async function onSubmit(e) {
    e.preventDefault()
    setError('')
    setBusy(true)
    try {
      await authApi.register(form)
      // Log the new user in straight away
            const created = await login(form.email, form.password)
      navigate(created.role === 'FARMER' ? '/farmer/products/new' : '/')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  const input =
    'mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-brand-500'

  return (
    <div className="mx-auto mt-10 max-w-md rounded-2xl border border-slate-200 bg-white p-8 shadow-sm">
      <h1 className="text-2xl font-bold text-brand-700">Create your account</h1>
      <p className="mt-1 text-sm text-slate-500">Buy fresh from farmers, or sell your harvest</p>

      <form onSubmit={onSubmit} className="mt-6 space-y-4">
        <div className="grid grid-cols-2 gap-2">
          {[
            { value: 'BUYER', label: 'I want to buy' },
            { value: 'FARMER', label: 'I am a farmer' },
          ].map((r) => (
            <button
              key={r.value}
              type="button"
              onClick={() => setForm({ ...form, role: r.value })}
              className={`rounded-lg border px-3 py-2 text-sm font-medium ${
                form.role === r.value
                  ? 'border-brand-700 bg-brand-50 text-brand-700'
                  : 'border-slate-300 text-slate-600'
              }`}
            >
              {r.label}
            </button>
          ))}
        </div>

        <label className="block text-sm text-slate-600">
          Full name
          <input name="name" required value={form.name} onChange={onChange} className={input} />
        </label>
        <label className="block text-sm text-slate-600">
          Email
          <input name="email" type="email" required value={form.email} onChange={onChange} className={input} />
        </label>
        <label className="block text-sm text-slate-600">
          Password
          <input
            name="password"
            type="password"
            required
            value={form.password}
            onChange={onChange}
            className={input}
          />
          <span className="text-xs text-slate-400">8 to 72 characters, with a letter and a digit</span>
        </label>

        {error && <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</p>}

        <button
          disabled={busy}
          className="w-full rounded-lg bg-brand-700 py-2.5 font-medium text-white hover:bg-brand-600 disabled:opacity-60"
        >
          {busy ? 'Creating account...' : 'Sign up'}
        </button>
      </form>

      <p className="mt-4 text-center text-sm text-slate-500">
        Already have an account?{' '}
        <Link to="/login" className="font-medium text-brand-700">
          Login
        </Link>
      </p>
    </div>
  )
}