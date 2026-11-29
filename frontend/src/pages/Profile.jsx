import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import * as authApi from '../api/auth'
import Alert from '../components/Alert'
import { useAuth } from '../context/AuthContext'
import { getErrorMessage } from '../utils/errors'
import { titleCase } from '../utils/format'
import { cardClass, inputClass, primaryButton } from '../utils/ui'

// Same rule as the backend: 8 to 72 characters, at least one letter and one digit
const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,72}$/

export default function Profile() {
  return (
    <div className="mx-auto grid max-w-4xl gap-5 md:grid-cols-2">
      <ProfileCard />
      <PasswordCard />
    </div>
  )
}

function ProfileCard() {
  const { user, updateUser } = useAuth()
  const queryClient = useQueryClient()
  const [form, setForm] = useState({
    name: user.name,
    phone: user.phone ?? '',
    city: user.city ?? '',
    state: user.state ?? '',
  })
  const [message, setMessage] = useState(null)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const mutation = useMutation({
    mutationFn: () =>
      authApi.updateProfile({
        name: form.name.trim(),
        // An empty field clears the value on the backend
        phone: form.phone.trim() || null,
        city: form.city.trim() || null,
        state: form.state.trim() || null,
      }),
    onSuccess: (updated) => {
      updateUser(updated)
      queryClient.invalidateQueries({ queryKey: ['products'] })
      setMessage({ type: 'success', text: 'Profile saved' })
    },
    onError: (err) => setMessage({ type: 'error', text: getErrorMessage(err) }),
  })

  return (
    <section className={`${cardClass} h-fit space-y-4`}>
      <div>
        <h1 className="text-xl font-bold">My profile</h1>
        <p className="text-sm text-slate-500">
          {user.email} ({titleCase(user.role)})
        </p>
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault()
          setMessage(null)
          mutation.mutate()
        }}
        className="space-y-3"
      >
        <label className="block text-sm text-slate-600">
          Full name
          <input name="name" required maxLength={100} value={form.name} onChange={onChange} className={inputClass} />
        </label>
        <label className="block text-sm text-slate-600">
          Mobile number
          <input name="phone" value={form.phone} onChange={onChange} placeholder="10 digits" className={inputClass} />
        </label>
        <div className="grid grid-cols-2 gap-3">
          <label className="block text-sm text-slate-600">
            City
            <input name="city" maxLength={60} value={form.city} onChange={onChange} className={inputClass} />
          </label>
          <label className="block text-sm text-slate-600">
            State
            <input name="state" maxLength={60} value={form.state} onChange={onChange} className={inputClass} />
          </label>
        </div>
        {user.role === 'FARMER' && (
          <p className="text-xs text-slate-500">
            Your city and state are shown to buyers with your products. Your phone number is never shown publicly.
          </p>
        )}

        <Alert type={message?.type}>{message?.text}</Alert>
        <button disabled={mutation.isPending} className={primaryButton}>
          {mutation.isPending ? 'Saving...' : 'Save profile'}
        </button>
      </form>
    </section>
  )
}

function PasswordCard() {
  const { applySession } = useAuth()
  const [form, setForm] = useState({ current: '', next: '', confirm: '' })
  const [message, setMessage] = useState(null)

  const onChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const mutation = useMutation({
    mutationFn: () => authApi.changePassword(form.current, form.next),
    onSuccess: (data) => {
      // Older tokens are rejected now, so the new one keeps this device logged in
      applySession(data.token, data.user)
      setForm({ current: '', next: '', confirm: '' })
      setMessage({ type: 'success', text: 'Password changed. Your other devices have been logged out.' })
    },
    onError: (err) => setMessage({ type: 'error', text: getErrorMessage(err) }),
  })

  function onSubmit(e) {
    e.preventDefault()
    setMessage(null)
    if (!PASSWORD_RULE.test(form.next)) {
      return setMessage({ type: 'error', text: 'New password must be 8 to 72 characters with a letter and a digit' })
    }
    if (form.next !== form.confirm) {
      return setMessage({ type: 'error', text: 'The two new passwords do not match' })
    }
    mutation.mutate()
  }

  return (
    <section className={`${cardClass} h-fit space-y-4`}>
      <h2 className="text-xl font-bold">Change password</h2>
      <form onSubmit={onSubmit} className="space-y-3">
        <label className="block text-sm text-slate-600">
          Current password
          <input
            name="current"
            type="password"
            required
            value={form.current}
            onChange={onChange}
            className={inputClass}
          />
        </label>
        <label className="block text-sm text-slate-600">
          New password
          <input name="next" type="password" required value={form.next} onChange={onChange} className={inputClass} />
        </label>
        <label className="block text-sm text-slate-600">
          Confirm new password
          <input
            name="confirm"
            type="password"
            required
            value={form.confirm}
            onChange={onChange}
            className={inputClass}
          />
        </label>

        <Alert type={message?.type}>{message?.text}</Alert>
        <button disabled={mutation.isPending} className={primaryButton}>
          {mutation.isPending ? 'Changing...' : 'Change password'}
        </button>
      </form>
    </section>
  )
}