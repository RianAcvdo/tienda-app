export async function api(ruta, method = 'GET', body) {
  const res = await fetch(`/api/${ruta}`, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined
  })
  if (!res.ok) {
    const error = await res.json().catch(() => ({}))
    throw new Error(error.detail || `Error ${res.status}: revisa los datos`)
  }
  return res.status === 204 ? null : res.json()
}
