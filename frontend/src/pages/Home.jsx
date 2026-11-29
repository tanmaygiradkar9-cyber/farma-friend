import { useEffect, useState } from 'react'
import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { ChevronLeft, ChevronRight, Search } from 'lucide-react'
import { fetchProducts } from '../api/products'
import ProductCard from '../components/ProductCard'
import { getErrorMessage } from '../utils/errors'
import { titleCase } from '../utils/format'

const CATEGORIES = ['VEGETABLE', 'FRUIT', 'GRAIN', 'PULSES', 'DAIRY', 'OTHER']

const MODES = [
  { label: 'All', value: '' },
  { label: 'Ready now', value: 'false' },
  { label: 'Pre-book', value: 'true' },
]

const SORTS = [
  { label: 'Newest first', sortBy: 'createdAt', direction: 'desc' },
  { label: 'Price: low to high', sortBy: 'pricePerKg', direction: 'asc' },
  { label: 'Price: high to low', sortBy: 'pricePerKg', direction: 'desc' },
  { label: 'Name: A to Z', sortBy: 'name', direction: 'asc' },
]

const cardClass = 'rounded-2xl border border-slate-200 bg-white p-5 shadow-sm'

function Chip({ active, onClick, children }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`rounded-lg px-3 py-1.5 text-sm font-medium transition ${
        active ? 'bg-brand-700 text-white' : 'bg-slate-100 text-slate-600 hover:bg-slate-200'
      }`}
    >
      {children}
    </button>
  )
}

export default function Home() {
  const [searchText, setSearchText] = useState('')
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('')
  const [mode, setMode] = useState('')
  const [minPrice, setMinPrice] = useState('')
  const [maxPrice, setMaxPrice] = useState('')
  const [sortIndex, setSortIndex] = useState(0)
  const [page, setPage] = useState(0)

  // Wait until the user stops typing before asking the backend
  useEffect(() => {
    const timer = setTimeout(() => {
      setSearch(searchText.trim())
      setPage(0)
    }, 400)
    return () => clearTimeout(timer)
  }, [searchText])

  // Any filter change goes back to the first page
  const changeFilter = (setter) => (value) => {
    setter(value)
    setPage(0)
  }

  const sort = SORTS[sortIndex]
  const { data, isLoading, isError, error, isFetching } = useQuery({
    queryKey: ['products', { search, category, mode, minPrice, maxPrice, sortIndex, page }],
    queryFn: () =>
      fetchProducts({
        search,
        category,
        preBooking: mode,
        minPrice,
        maxPrice,
        sortBy: sort.sortBy,
        direction: sort.direction,
        page,
        size: 8,
      }),
    placeholderData: keepPreviousData,
  })

  const today = new Date().toLocaleDateString('en-IN', { weekday: 'long', day: 'numeric', month: 'long' })

  return (
    <div className="space-y-5">
      {/* Row 1: search and categories */}
      <div className="grid gap-5 md:grid-cols-2">
        <section className={cardClass}>
          <h2 className="mb-3 text-sm font-semibold text-slate-700">Search</h2>
          <div className="flex items-center gap-2 rounded-lg border border-slate-300 px-3 py-2 focus-within:border-brand-500">
            <Search size={18} className="text-slate-400" />
            <input
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
              placeholder="Search tomato, mango, wheat..."
              className="w-full bg-transparent text-sm outline-none"
            />
          </div>
        </section>

        <section className={cardClass}>
          <h2 className="mb-3 text-sm font-semibold text-slate-700">Category</h2>
          <div className="flex flex-wrap gap-2">
            <Chip active={category === ''} onClick={() => changeFilter(setCategory)('')}>
              All
            </Chip>
            {CATEGORIES.map((c) => (
              <Chip key={c} active={category === c} onClick={() => changeFilter(setCategory)(c)}>
                {titleCase(c)}
              </Chip>
            ))}
          </div>
        </section>
      </div>

      {/* Row 2: summary and filters */}
      <div className="grid gap-5 lg:grid-cols-[300px_1fr]">
        <section className={`${cardClass} flex flex-col items-center justify-center text-center`}>
          <p className="text-sm font-semibold text-slate-700">Today</p>
          <p className="text-xs text-slate-500">{today}</p>
          <p className="mt-4 text-5xl font-bold text-brand-700">{data ? data.totalElements : '-'}</p>
          <p className="text-sm text-slate-500">products match</p>
          {data && data.totalPages > 0 && (
            <p className="mt-2 text-xs text-slate-400">
              Page {data.page + 1} of {data.totalPages}
            </p>
          )}
        </section>

        <section className={`${cardClass} space-y-4`}>
          <div>
            <h2 className="mb-2 text-sm font-semibold text-slate-700">Availability</h2>
            <div className="flex flex-wrap gap-2">
              {MODES.map((m) => (
                <Chip key={m.label} active={mode === m.value} onClick={() => changeFilter(setMode)(m.value)}>
                  {m.label}
                </Chip>
              ))}
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-3">
            <label className="text-sm text-slate-600">
              Min price (per kg)
              <input
                type="number"
                min="0"
                value={minPrice}
                onChange={(e) => changeFilter(setMinPrice)(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-brand-500"
              />
            </label>
            <label className="text-sm text-slate-600">
              Max price (per kg)
              <input
                type="number"
                min="0"
                value={maxPrice}
                onChange={(e) => changeFilter(setMaxPrice)(e.target.value)}
                className="mt-1 w-full rounded-lg border border-slate-300 px-3 py-2 outline-none focus:border-brand-500"
              />
            </label>
            <label className="text-sm text-slate-600">
              Sort by
              <select
                value={sortIndex}
                onChange={(e) => changeFilter(setSortIndex)(Number(e.target.value))}
                className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 outline-none focus:border-brand-500"
              >
                {SORTS.map((s, i) => (
                  <option key={s.label} value={i}>
                    {s.label}
                  </option>
                ))}
              </select>
            </label>
          </div>
        </section>
      </div>

      {/* Row 3: product grid */}
      <section>
        <h2 className="mb-3 text-lg font-semibold">Fresh from the farms</h2>

        {isError && (
          <p className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{getErrorMessage(error)}</p>
        )}

        {isLoading ? (
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
            {Array.from({ length: 8 }).map((_, i) => (
              <div key={i} className="h-72 animate-pulse rounded-2xl bg-slate-200" />
            ))}
          </div>
        ) : data && data.content.length === 0 ? (
          <p className="rounded-2xl border border-dashed border-slate-300 p-10 text-center text-slate-500">
            No products found. Try changing the filters.
          </p>
        ) : (
          <div
            className={`grid gap-5 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 ${isFetching ? 'opacity-60' : ''}`}
          >
            {data?.content.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        )}

        {data && data.totalPages > 1 && (
          <div className="mt-6 flex items-center justify-center gap-3">
            <button
              onClick={() => setPage(page - 1)}
              disabled={page === 0}
              className="flex items-center gap-1 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm disabled:opacity-40"
            >
              <ChevronLeft size={16} /> Previous
            </button>
            <span className="text-sm text-slate-500">
              Page {data.page + 1} of {data.totalPages}
            </span>
            <button
              onClick={() => setPage(page + 1)}
              disabled={data.last}
              className="flex items-center gap-1 rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm disabled:opacity-40"
            >
              Next <ChevronRight size={16} />
            </button>
          </div>
        )}
      </section>
    </div>
  )
}