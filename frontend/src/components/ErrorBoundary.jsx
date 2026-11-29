import { Component } from 'react'

// Shows the error on screen instead of a blank page when a component crashes while rendering
export default class ErrorBoundary extends Component {
  state = { error: null }

  static getDerivedStateFromError(error) {
    return { error }
  }

  componentDidCatch(error, info) {
    console.error('Render error:', error, info.componentStack)
  }

  render() {
    if (!this.state.error) return this.props.children

    return (
      <div className="mx-auto mt-16 max-w-2xl rounded-2xl border border-red-200 bg-red-50 p-6">
        <h1 className="text-xl font-bold text-red-800">Something went wrong</h1>
        <p className="mt-2 break-words text-sm text-red-700">
          {String(this.state.error.message || this.state.error)}
        </p>
        <button
          onClick={() => window.location.reload()}
          className="mt-4 rounded-lg bg-red-700 px-4 py-2 text-sm text-white"
        >
          Reload
        </button>
      </div>
    )
  }
}