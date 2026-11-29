export default function Alert({ type = 'error', children }) {
  if (!children) return null
  const style = type === 'success' ? 'bg-green-50 text-green-800' : 'bg-red-50 text-red-700'
  return <p className={`rounded-lg p-3 text-sm ${style}`}>{children}</p>
}