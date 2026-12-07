import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { BrowserRouter, Route, Routes } from 'react-router'
import { AccueilPage } from './pages/AccueilPage'
import { DetenusPage } from './pages/DetenusPage'

const queryClient = new QueryClient()

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<AccueilPage />} />
          <Route path="/detenus" element={<DetenusPage />} />
        </Routes>
      </BrowserRouter>
    </QueryClientProvider>
  )
}
