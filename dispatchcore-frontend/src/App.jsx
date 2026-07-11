import { BrowserRouter, Routes, Route } from 'react-router-dom'
import HomePage from './routes/HomePage.jsx'

/**
 * Root routing shell.
 *
 * Only one route exists in Milestone 1. Role-specific routes (customer/
 * operator/manager/delivery/admin) are added starting with Milestone 3
 * (Auth frontend) once protected routing has something to protect.
 */
function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
