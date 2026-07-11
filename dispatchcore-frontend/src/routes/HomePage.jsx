import { useEffect, useState } from 'react'
import apiClient from '../api/client'

/**
 * Milestone 1 placeholder landing page.
 *
 * Pings the backend health endpoint on mount purely to give a visible,
 * honest signal of whether the frontend can actually reach the backend —
 * useful for verifying the Docker Compose network wiring works end to end.
 * No routing, no auth, no real screens yet — those arrive starting Milestone 3.
 */
function HomePage() {
  const [health, setHealth] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    apiClient
      .get('/health')
      .then((res) => setHealth(res.data))
      .catch((err) => setError(err.message))
  }, [])

  return (
    <main style={{ fontFamily: 'system-ui, sans-serif', padding: '2rem', maxWidth: 640, margin: '0 auto' }}>
      <h1>DispatchCore</h1>
      <p>Order Fulfillment &amp; Inventory Management Platform</p>
      <p style={{ color: '#666' }}>Milestone 1 — Project Scaffolding</p>

      <section style={{ marginTop: '2rem', padding: '1rem', border: '1px solid #ddd', borderRadius: 8 }}>
        <h2 style={{ fontSize: '1rem', marginTop: 0 }}>Backend connectivity check</h2>
        {health && (
          <pre style={{ background: '#f4f4f4', padding: '0.75rem', borderRadius: 4 }}>
            {JSON.stringify(health, null, 2)}
          </pre>
        )}
        {error && (
          <p style={{ color: '#b00020' }}>
            Could not reach backend at {import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1'}: {error}
          </p>
        )}
        {!health && !error && <p>Checking backend...</p>}
      </section>
    </main>
  )
}

export default HomePage
