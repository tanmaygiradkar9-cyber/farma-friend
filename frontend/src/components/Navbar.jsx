import { useQuery } from '@tanstack/react-query'
import { Bell, Leaf, LogOut, ShoppingCart } from 'lucide-react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { fetchCart } from '../api/cart'
import { fetchUnreadCount } from '../api/notifications'
import { useAuth } from '../context/AuthContext'
import { titleCase } from '../utils/format'

// The links each role sees after "Marketplace"
const ROLE_LINKS = {
  BUYER: [
    { to: '/orders', label: 'My orders' },
    { to: '/prebookings', label: 'Pre-bookings' },
    { to: '/addresses', label: 'Addresses' },
  ],
  FARMER: [
    { to: '/farmer', label: 'Dashboard', end: true },
    { to: '/farmer/products', label: 'My products' },
    { to: '/farmer/orders', label: 'Orders' },
    { to: '/farmer/prebookings', label: 'Pre-bookings' },
  ],
  ADMIN: [{ to: '/admin', label: 'Admin' }],
}

export default function Navbar() {
  const { user, loading, logout } = useAuth()
  const navigate = useNavigate()
  const isBuyer = user?.role === 'BUYER'

  const { data: cart } = useQuery({ queryKey: ['cart'], queryFn: fetchCart, enabled: isBuyer })
  // Checked again every 30 seconds, so a new notification shows up on its own
  const { data: unread = 0 } = useQuery({
    queryKey: ['unread'],
    queryFn: fetchUnreadCount,
    enabled: Boolean(user),
    refetchInterval: 30000,
  })
  const cartCount = cart?.items.length ?? 0

  const links = [{ to: '/', label: 'Marketplace', end: true }, ...(ROLE_LINKS[user?.role] ?? [])]

  const linkClass = ({ isActive }) =>
    isActive ? 'font-semibold text-brand-700' : 'text-slate-500 hover:text-brand-700'

  function handleLogout() {
    logout()
    navigate('/')
  }

  const iconLink = 'relative rounded-lg p-2 text-slate-600 hover:bg-slate-100'
  const badge =
    'absolute -right-0.5 -top-0.5 flex h-5 min-w-5 items-center justify-center rounded-full bg-brand-700 px-1 text-xs font-semibold text-white'

  return (
    <header className="sticky top-0 z-20 border-b border-slate-200 bg-white/90 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-7xl items-center justify-between px-4">
        <div className="flex items-center gap-8">
          <Link to="/" className="flex items-center gap-2 text-lg font-bold text-brand-700">
            <Leaf size={22} /> Farma Friend
          </Link>
          <nav className="hidden gap-6 text-sm md:flex">
            {links.map((l) => (
              <NavLink key={l.to} to={l.to} end={l.end} className={linkClass}>
                {l.label}
              </NavLink>
            ))}
          </nav>
        </div>

        <div className="flex items-center gap-2">
          {user && (
            <Link to="/notifications" className={iconLink} aria-label="Notifications">
              <Bell size={22} />
              {unread > 0 && <span className={badge}>{unread > 9 ? '9+' : unread}</span>}
            </Link>
          )}

          {isBuyer && (
            <Link to="/cart" className={iconLink} aria-label="Cart">
              <ShoppingCart size={22} />
              {cartCount > 0 && <span className={badge}>{cartCount}</span>}
            </Link>
          )}

          {loading ? null : user ? (
            <>
              <Link to="/profile" className="flex items-center gap-2" title="My profile">
                <span className="hidden text-sm text-slate-600 lg:block">
                  Hello, <b>{user.name}</b>
                </span>
                <span className="hidden rounded-full bg-brand-50 px-2 py-0.5 text-xs text-brand-700 lg:block">
                  {titleCase(user.role)}
                </span>
                <span className="flex h-9 w-9 items-center justify-center rounded-full bg-brand-100 font-semibold text-brand-700">
                  {user.name.charAt(0).toUpperCase()}
                </span>
              </Link>
              <button
                onClick={handleLogout}
                className="ml-1 flex items-center gap-1.5 rounded-lg bg-brand-700 px-3 py-2 text-sm font-medium text-white hover:bg-brand-600"
              >
                <LogOut size={16} /> <span className="hidden sm:inline">Logout</span>
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="px-2 text-sm font-medium text-slate-600 hover:text-brand-700">
                Login
              </Link>
              <Link
                to="/register"
                className="rounded-lg bg-brand-700 px-4 py-2 text-sm font-medium text-white hover:bg-brand-600"
              >
                Sign up
              </Link>
            </>
          )}
        </div>
      </div>

      {/* Small screens: the links move to a scrollable row under the bar */}
      <nav className="flex gap-5 overflow-x-auto px-4 pb-2 text-sm md:hidden">
        {links.map((l) => (
          <NavLink key={l.to} to={l.to} end={l.end} className={`${linkClass} whitespace-nowrap`}>
            {l.label}
          </NavLink>
        ))}
      </nav>
    </header>
  )
}