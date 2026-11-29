// Turns any backend error into one readable sentence
export function getErrorMessage(error) {
  if (!error.response) return 'Cannot reach the server. Please check your connection.'

  const data = error.response.data
  if (data?.fieldErrors) {
    return Object.entries(data.fieldErrors)
      .map(([field, message]) => `${field}: ${message}`)
      .join(', ')
  }
  return data?.error || 'Something went wrong. Please try again.'
}