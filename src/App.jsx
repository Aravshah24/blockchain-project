import React from 'react'
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import { ProtectedRoute, GuestRoute, RoleBasedRoute } from './components/ProtectedRoute'

// Auth Pages
import Landing from './pages/Landing'

// Main Pages
import Dashboard from './pages/Dashboard'
import TradeContracts from './pages/Trade/Contracts'
import CreateTradeContract from './pages/Trade/CreateTrade'
import TradeDetails from './pages/Trade/TradeDetails'
import LettersOfCredit from './pages/LOC/List'
import CreateLetterOfCredit from './pages/LOC/Create'
import BlockchainMonitor from './pages/Blockchain/Monitor'
import FraudDetection from './pages/Fraud/Detection'
import ShipmentTracking from './pages/Shipment/Tracking'
import AuditLogs from './pages/AuditLogs'
import { InvoiceFinancing, Settlement, UserManagement } from './pages/Placeholders'
import Settings from './pages/Settings'
import { NotFound, Forbidden } from './pages/ErrorPages'

function App() {
  return (
    <Router>
      <AuthProvider>
        <Routes>
          {/* Landing / Authentication Routes */}
          <Route
            path="/"
            element={
              <GuestRoute>
                <Landing />
              </GuestRoute>
            }
          />
          <Route
            path="/login"
            element={
              <GuestRoute>
                <Landing />
              </GuestRoute>
            }
          />
          <Route
            path="/register"
            element={
              <GuestRoute>
                <Landing />
              </GuestRoute>
            }
          />

          {/* Protected Routes */}
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <Dashboard />
              </ProtectedRoute>
            }
          />

          {/* Trade Finance Routes */}
          <Route
            path="/trade/contracts"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER', 'EXPORTER', 'BANK_OFFICER']}>
                <TradeContracts />
              </RoleBasedRoute>
            }
          />
          <Route
            path="/trade/contracts/:id"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER', 'EXPORTER', 'BANK_OFFICER']}>
                <TradeDetails />
              </RoleBasedRoute>
            }
          />
          <Route
            path="/trade/create"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER']}>
                <CreateTradeContract />
              </RoleBasedRoute>
            }
          />
          <Route
            path="/trade/edit/:id"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER']}>
                <CreateTradeContract />
              </RoleBasedRoute>
            }
          />

          {/* LoC Routes */}
          <Route
            path="/loc/list"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER', 'EXPORTER', 'BANK_OFFICER']}>
                <LettersOfCredit />
              </RoleBasedRoute>
            }
          />
          <Route
            path="/loc/create"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER']}>
                <CreateLetterOfCredit />
              </RoleBasedRoute>
            }
          />

          {/* Invoice Financing Routes */}
          <Route
            path="/invoices/list"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'EXPORTER', 'BANK_OFFICER']}>
                <InvoiceFinancing />
              </RoleBasedRoute>
            }
          />
          <Route
            path="/invoices/upload"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'EXPORTER']}>
                <InvoiceFinancing />
              </RoleBasedRoute>
            }
          />

          {/* Shipment Routes */}
          <Route
            path="/shipments"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'IMPORTER', 'EXPORTER', 'SHIPPING_AGENCY']}>
                <ShipmentTracking />
              </RoleBasedRoute>
            }
          />

          {/* Blockchain Routes */}
          <Route
            path="/blockchain"
            element={
              <ProtectedRoute>
                <BlockchainMonitor />
              </ProtectedRoute>
            }
          />

          {/* Fraud Detection Routes */}
          <Route
            path="/fraud"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'BANK_OFFICER']}>
                <FraudDetection />
              </RoleBasedRoute>
            }
          />

          {/* Settlement Routes */}
          <Route
            path="/settlement"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'BANK_OFFICER']}>
                <Settlement />
              </RoleBasedRoute>
            }
          />

          {/* Audit Routes */}
          <Route
            path="/audit"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN', 'BANK_OFFICER']}>
                <AuditLogs />
              </RoleBasedRoute>
            }
          />

          {/* Admin Routes */}
          <Route
            path="/admin/users"
            element={
              <RoleBasedRoute allowedRoles={['ADMIN']}>
                <UserManagement />
              </RoleBasedRoute>
            }
          />

          {/* Settings Routes */}
          <Route
            path="/settings"
            element={
              <ProtectedRoute>
                <Settings />
              </ProtectedRoute>
            }
          />
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <Settings />
              </ProtectedRoute>
            }
          />

          {/* Error Pages */}
          <Route path="/403" element={<Forbidden />} />
          <Route path="/404" element={<NotFound />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </AuthProvider>
    </Router>
  )
}

export default App
