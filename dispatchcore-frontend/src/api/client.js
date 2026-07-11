import axios from 'axios'

// DispatchCore API client — Milestone 1.
//
// This is intentionally a bare Axios instance with no auth interceptor yet.
// The JWT-attaching / refresh-on-401 interceptor arrives in Milestone 3
// (Auth frontend), once the backend actually issues tokens (Milestone 2).
// Adding it now would be dead code with nothing to test it against.

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1'

const apiClient = axios.create({
  baseURL,
  headers: {
    'Content-Type': 'application/json'
  }
})

export default apiClient
