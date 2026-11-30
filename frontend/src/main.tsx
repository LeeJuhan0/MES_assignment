import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import './styles/tokens.css'
import './styles/global.css'
import { Layout } from './components/Layout'
import { ToastProvider, WorkerProvider } from './components/ui'
import { Assistant } from './pages/Assistant'
import { Auth } from './pages/Auth'
import { DashboardPage } from './pages/Dashboard'
import { EquipmentPage } from './pages/Equipment'
import { LotHistoryPage } from './pages/LotHistory'
import { Notifications } from './pages/Notifications'
import { Reports } from './pages/Reports'
import { Stocks } from './pages/Stocks'
import { Work } from './pages/Work'
import { WorkOrders } from './pages/WorkOrders'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <ToastProvider>
        <WorkerProvider>
          <Routes>
            <Route path="/auth" element={<Auth />} />
            <Route element={<Layout />}>
              <Route index element={<DashboardPage />} />
              <Route path="work-orders" element={<WorkOrders />} />
              <Route path="work" element={<Work />} />
              <Route path="stocks" element={<Stocks />} />
              <Route path="lots" element={<LotHistoryPage />} />
              <Route path="equipment" element={<EquipmentPage />} />
              <Route path="notifications" element={<Notifications />} />
              <Route path="reports" element={<Reports />} />
              <Route path="assistant" element={<Assistant />} />
            </Route>
          </Routes>
        </WorkerProvider>
      </ToastProvider>
    </BrowserRouter>
  </StrictMode>,
)
