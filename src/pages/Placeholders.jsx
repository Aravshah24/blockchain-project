import React, { useState, useEffect } from 'react'
import { LayoutWithSidebar } from '../components/Layout'
import { Card, Button, StatusBadge, Badge, Input } from '../components/UI'
import { useAuth } from '../context/AuthContext'
import { invoiceService, settlementService, userService } from '../services/api'
import { Upload, FileText, CheckCircle, Shield, AlertCircle, DollarSign, UserCheck, Settings as SettingsIcon } from 'lucide-react'

// ==========================================
// 1. INVOICE FINANCING COMPONENT
// ==========================================
export const InvoiceFinancing = () => {
  const { user } = useAuth()
  const [invoices, setInvoices] = useState([])
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(null)

  // Upload Form State
  const [invoiceNumber, setInvoiceNumber] = useState('')
  const [exporterName, setExporterName] = useState(user?.institution?.name || '')
  const [requestedAmount, setRequestedAmount] = useState('')
  const [currency, setCurrency] = useState('USD')
  const [selectedFile, setSelectedFile] = useState(null)

  const fetchInvoices = async () => {
    try {
      setLoading(true)
      const res = await invoiceService.getInvoices || invoiceService.listInvoices()
      // Fallback check if service method is named listInvoices or getInvoices
      const data = res.data || []
      setInvoices(data)
    } catch (err) {
      console.error('Error fetching invoices:', err)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchInvoices()
  }, [])

  const handleUpload = async (e) => {
    e.preventDefault()
    if (!invoiceNumber || !requestedAmount) {
      alert('Please fill out Invoice Number and Amount')
      return
    }
    try {
      setActionLoading('upload')
      await invoiceService.uploadInvoice(selectedFile, {
        invoiceNumber,
        exporterName: user?.institution?.name || exporterName,
        requestedAmount: parseFloat(requestedAmount),
        currency
      })
      alert('Invoice uploaded successfully!')
      setInvoiceNumber('')
      setRequestedAmount('')
      setSelectedFile(null)
      fetchInvoices()
    } catch (err) {
      console.error(err)
      alert('Upload failed: ' + (err.response?.data?.message || err.message))
    } finally {
      setActionLoading(null)
    }
  }

  const handleVerify = async (invNum) => {
    try {
      setActionLoading(`verify-${invNum}`)
      await invoiceService.verifyInvoice(invNum)
      alert('Invoice authenticity verified on the ledger!')
      fetchInvoices()
    } catch (err) {
      console.error(err)
      alert('Verification failed')
    } finally {
      setActionLoading(null)
    }
  }

  const handleRequestFinancing = async (invNum, amount) => {
    try {
      setActionLoading(`finance-${invNum}`)
      await invoiceService.requestFinancing(invNum, amount)
      alert('Financing request submitted to the bank!')
      fetchInvoices()
    } catch (err) {
      console.error(err)
      alert('Financing request failed')
    } finally {
      setActionLoading(null)
    }
  }

  const getStatusText = (status) => {
    if (!status) return 'Uploaded'
    const s = status.replace('_', ' ').toLowerCase()
    return s.charAt(0).toUpperCase() + s.slice(1)
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6 max-w-7xl mx-auto">
        <div className="border-b border-slate-200 pb-4">
          <h1 className="text-3xl font-bold text-slate-900 mb-2">Invoice Financing</h1>
          <p className="text-slate-650">Verify invoice authenticity and obtain quick working capital liquidity from financing banks.</p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Exporter Upload Form */}
          {(user?.role === 'EXPORTER' || user?.role === 'ADMIN') && (
            <div className="lg:col-span-1">
              <Card className="p-6 space-y-4 border border-slate-200">
                <h2 className="text-lg font-semibold text-slate-900 flex items-center gap-2">
                  <Upload className="w-5 h-5 text-brand-600" /> Request Financing
                </h2>
                <form onSubmit={handleUpload} className="space-y-3">
                  <Input
                    label="Invoice Number"
                    placeholder="e.g. INV-2026-904"
                    value={invoiceNumber}
                    onChange={(e) => setInvoiceNumber(e.target.value)}
                    required
                  />
                  <Input
                    label="Exporter / Institution Name"
                    value={user?.institution?.name || exporterName}
                    onChange={(e) => setExporterName(e.target.value)}
                    disabled={!!user?.institution?.name}
                    required
                  />
                  <div className="grid grid-cols-3 gap-2">
                    <div className="col-span-2">
                      <Input
                        label="Requested Amount"
                        type="number"
                        placeholder="e.g. 50000"
                        value={requestedAmount}
                        onChange={(e) => setRequestedAmount(e.target.value)}
                        required
                      />
                    </div>
                    <div>
                      <label className="block text-sm font-medium text-slate-700 mb-2">Currency</label>
                      <select
                        className="input text-sm h-[42px]"
                        value={currency}
                        onChange={(e) => setCurrency(e.target.value)}
                      >
                        <option value="USD">USD</option>
                        <option value="EUR">EUR</option>
                        <option value="GBP">GBP</option>
                      </select>
                    </div>
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-2">Invoice PDF Document</label>
                    <input
                      type="file"
                      className="text-sm text-slate-600 w-full"
                      onChange={(e) => setSelectedFile(e.target.files[0])}
                    />
                  </div>
                  <Button
                    type="submit"
                    variant="primary"
                    className="w-full justify-center gap-2 mt-4"
                    isLoading={actionLoading === 'upload'}
                  >
                    <FileText className="w-4 h-4" /> Upload & Request
                  </Button>
                </form>
              </Card>
            </div>
          )}

          {/* Invoices List */}
          <div className={(user?.role === 'EXPORTER' || user?.role === 'ADMIN') ? 'lg:col-span-2 space-y-4' : 'lg:col-span-3 space-y-4'}>
            <Card className="p-6 border border-slate-200">
              <h2 className="text-lg font-semibold text-slate-900 mb-4 flex items-center gap-2">
                <FileText className="w-5 h-5 text-brand-600" /> Active Invoice Records
              </h2>
              {loading ? (
                <div className="p-12 text-center text-slate-500">Loading invoices...</div>
              ) : invoices.length === 0 ? (
                <div className="p-12 text-center text-slate-500 bg-slate-50 rounded-lg">No active invoices found.</div>
              ) : (
                <div className="overflow-x-auto">
                  <table className="w-full text-sm text-left">
                    <thead>
                      <tr className="border-b border-slate-200 text-slate-500">
                        <th className="pb-3 font-semibold">Invoice No</th>
                        <th className="pb-3 font-semibold">Exporter</th>
                        <th className="pb-3 font-semibold">Requested Amount</th>
                        <th className="pb-3 font-semibold">Status</th>
                        <th className="pb-3 font-semibold text-right">Actions</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100 text-slate-800">
                      {invoices.map((inv) => (
                        <tr key={inv.id || inv.invoiceNumber} className="hover:bg-slate-50/50">
                          <td className="py-4 font-semibold text-brand-700">
                            {inv.invoiceNumber}
                            {inv.blockchainHash && (
                              <span className="block font-mono text-[10px] text-slate-400 font-normal truncate max-w-[120px]" title={inv.blockchainHash}>
                                Tx: {inv.blockchainHash}
                              </span>
                            )}
                          </td>
                          <td className="py-4">{inv.exporterName}</td>
                          <td className="py-4 font-medium">{inv.currency} {inv.requestedAmount?.toLocaleString()}</td>
                          <td className="py-4">
                            <StatusBadge status={getStatusText(inv.status)} />
                          </td>
                          <td className="py-4 text-right space-x-2">
                            {/* Bank Officer Actions */}
                            {inv.status === 'UPLOADED' && (user?.role === 'BANK_OFFICER' || user?.role === 'ADMIN') && (
                              <Button
                                size="sm"
                                variant="secondary"
                                onClick={() => handleVerify(inv.invoiceNumber)}
                                isLoading={actionLoading === `verify-${inv.invoiceNumber}`}
                                className="gap-1.5"
                              >
                                <Shield className="w-3.5 h-3.5" /> Verify
                              </Button>
                            )}
                            {inv.status === 'VERIFIED' && (user?.role === 'BANK_OFFICER' || user?.role === 'ADMIN') && (
                              <Button
                                size="sm"
                                variant="success"
                                onClick={() => handleRequestFinancing(inv.invoiceNumber, inv.requestedAmount)}
                                isLoading={actionLoading === `finance-${inv.invoiceNumber}`}
                                className="gap-1.5"
                              >
                                <CheckCircle className="w-3.5 h-3.5" /> Approve Finance
                              </Button>
                            )}
                            {inv.status !== 'UPLOADED' && inv.status !== 'VERIFIED' && (
                              <span className="text-xs text-slate-400 font-medium">No actions pending</span>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </Card>
          </div>
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

// ==========================================
// 2. INTERBANK SETTLEMENT COMPONENT
// ==========================================
export const Settlement = () => {
  const { user } = useAuth()
  const [settlements, setSettlements] = useState([])
  const [loading, setLoading] = useState(true)
  const [approvingId, setApprovingId] = useState(null)

  const fetchSettlements = async () => {
    try {
      setLoading(true)
      const res = await settlementService.getSettlements()
      setSettlements(res.data || [])
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchSettlements()
  }, [])

  const handleApprove = async (id) => {
    setApprovingId(id)
    try {
      await settlementService.approveSettlement(id, user?.institution?.name || 'Financing Bank')
      alert('Settlement approved and finalized on Corda Ledger!')
      fetchSettlements()
    } catch (err) {
      console.error(err)
      alert('Approval failed')
    } finally {
      setApprovingId(null)
    }
  }

  const getStatusStyle = (status) => {
    if (!status) return 'Pending'
    const s = status.toLowerCase()
    return s.charAt(0).toUpperCase() + s.slice(1)
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6 max-w-7xl mx-auto">
        <div className="border-b border-slate-200 pb-4">
          <h1 className="text-3xl font-bold text-slate-900 mb-2">Interbank Settlement</h1>
          <p className="text-slate-650">Real-time interbank funds transfer clearing and ledger coordination matching delivery receipts.</p>
        </div>

        <Card className="p-6 border border-slate-200">
          <h2 className="text-lg font-semibold text-slate-900 mb-4 flex items-center gap-2">
            <DollarSign className="w-5 h-5 text-brand-600" /> Ledger Settlement Records
          </h2>

          {loading ? (
            <div className="p-12 text-center text-slate-500">Loading settlements...</div>
          ) : settlements.length === 0 ? (
            <div className="p-12 text-center text-slate-500 bg-slate-50 rounded-lg">No active settlement transactions found.</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-500">
                    <th className="pb-3 font-semibold">Settlement No</th>
                    <th className="pb-3 font-semibold">From Bank</th>
                    <th className="pb-3 font-semibold">To Bank</th>
                    <th className="pb-3 font-semibold">Amount</th>
                    <th className="pb-3 font-semibold">Status</th>
                    <th className="pb-3 font-semibold text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-slate-800">
                  {settlements.map((s) => (
                    <tr key={s.id || s.settlementNumber} className="hover:bg-slate-50/50">
                      <td className="py-4 font-semibold text-brand-700">
                        {s.settlementNumber}
                        {s.blockchainHash && (
                          <span className="block font-mono text-[10px] text-slate-400 font-normal truncate max-w-[150px]" title={s.blockchainHash}>
                            Tx: {s.blockchainHash}
                          </span>
                        )}
                      </td>
                      <td className="py-4">{s.fromBank}</td>
                      <td className="py-4">{s.toBank}</td>
                      <td className="py-4 font-semibold">{s.currency} {s.amount?.toLocaleString()}</td>
                      <td className="py-4">
                        <StatusBadge status={getStatusStyle(s.status)} />
                      </td>
                      <td className="py-4 text-right">
                        {(s.status === 'PENDING' || s.status === 'PROCESSING') && (user?.role === 'BANK_OFFICER' || user?.role === 'ADMIN') ? (
                          <Button
                            size="sm"
                            variant="success"
                            onClick={() => handleApprove(s.id)}
                            isLoading={approvingId === s.id}
                            className="gap-1"
                          >
                            <CheckCircle className="w-3.5 h-3.5" /> Approve & Settle
                          </Button>
                        ) : (
                          <span className="text-xs text-slate-450">Settled & Locked</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      </div>
    </LayoutWithSidebar>
  )
}

// ==========================================
// 3. USER MANAGEMENT COMPONENT (ADMIN ONLY)
// ==========================================
export const UserManagement = () => {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(null)

  const fetchUsers = async () => {
    try {
      setLoading(true)
      const res = await userService.getUsers()
      setUsers(res.data || [])
    } catch (err) {
      console.error(err)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchUsers()
  }, [])

  const handleKycVerify = async (userId, currentStatus) => {
    const nextStatus = currentStatus === 'VERIFIED' ? 'NOT_APPLICABLE' : 'VERIFIED'
    try {
      setActionLoading(`kyc-${userId}`)
      await userService.updateUser(userId, { kycStatus: nextStatus })
      alert(`User KYC updated to ${nextStatus}`)
      fetchUsers()
    } catch (err) {
      console.error(err)
      alert('KYC update failed')
    } finally {
      setActionLoading(null)
    }
  }

  const handleUpdateCredit = async (userId, currentLimit) => {
    const amountStr = prompt('Enter new Credit Limit ($):', currentLimit || '0')
    if (amountStr === null) return
    const amount = parseFloat(amountStr)
    if (isNaN(amount) || amount < 0) {
      alert('Invalid limit value')
      return
    }
    try {
      setActionLoading(`credit-${userId}`)
      await userService.updateUser(userId, { creditLimit: amount })
      alert('Credit limit updated successfully!')
      fetchUsers()
    } catch (err) {
      console.error(err)
      alert('Failed to update credit limit')
    } finally {
      setActionLoading(null)
    }
  }

  const getKycBadge = (status) => {
    if (status === 'VERIFIED') return <Badge variant="success">Verified</Badge>
    if (status === 'REJECTED') return <Badge variant="danger">Rejected</Badge>
    return <Badge variant="warning">Unverified</Badge>
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6 max-w-7xl mx-auto">
        <div className="border-b border-slate-200 pb-4">
          <h1 className="text-3xl font-bold text-slate-900 mb-2">User Management</h1>
          <p className="text-slate-655">Configure user credit, risk profiles, and KYC validation credentials for interbank compliance.</p>
        </div>

        <Card className="p-6 border border-slate-200">
          <h2 className="text-lg font-semibold text-slate-900 mb-4 flex items-center gap-2">
            <UserCheck className="w-5 h-5 text-brand-600" /> Platform Participant Accounts
          </h2>

          {loading ? (
            <div className="p-12 text-center text-slate-500">Loading user list...</div>
          ) : users.length === 0 ? (
            <div className="p-12 text-center text-slate-500 bg-slate-50 rounded-lg">No user accounts found.</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead>
                  <tr className="border-b border-slate-200 text-slate-500">
                    <th className="pb-3 font-semibold">Name / Institution</th>
                    <th className="pb-3 font-semibold">Email</th>
                    <th className="pb-3 font-semibold">Role</th>
                    <th className="pb-3 font-semibold">Credit Limit</th>
                    <th className="pb-3 font-semibold">KYC Status</th>
                    <th className="pb-3 font-semibold text-right">Actions</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-100 text-slate-800">
                  {users.map((u) => (
                    <tr key={u.id} className="hover:bg-slate-50/50">
                      <td className="py-4">
                        <div className="font-semibold text-slate-900">{u.name}</div>
                        <div className="text-xs text-slate-500">{u.institution?.name || u.institutionId || 'Individual'}</div>
                      </td>
                      <td className="py-4">{u.email}</td>
                      <td className="py-4 font-mono text-xs">{u.role}</td>
                      <td className="py-4">
                        {u.role === 'IMPORTER' ? (
                          <div>
                            <span className="font-semibold">${u.creditLimit?.toLocaleString() || 0}</span>
                            <span className="block text-[10px] text-slate-450">Used: ${u.creditUsed?.toLocaleString() || 0}</span>
                          </div>
                        ) : (
                          <span className="text-slate-400">-</span>
                        )}
                      </td>
                      <td className="py-4">{getKycBadge(u.kycStatus)}</td>
                      <td className="py-4 text-right space-x-2">
                        {u.role === 'IMPORTER' && (
                          <Button
                            size="sm"
                            variant="secondary"
                            onClick={() => handleUpdateCredit(u.id, u.creditLimit)}
                            isLoading={actionLoading === `credit-${u.id}`}
                          >
                            Limit
                          </Button>
                        )}
                        <Button
                          size="sm"
                          variant={u.kycStatus === 'VERIFIED' ? 'danger' : 'success'}
                          onClick={() => handleKycVerify(u.id, u.kycStatus)}
                          isLoading={actionLoading === `kyc-${u.id}`}
                        >
                          {u.kycStatus === 'VERIFIED' ? 'Revoke KYC' : 'Verify KYC'}
                        </Button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </Card>
      </div>
    </LayoutWithSidebar>
  )
}

// ==========================================
// 4. SETTINGS PLACEHOLDER
// ==========================================
export const Settings = () => (
  <LayoutWithSidebar>
    <div className="p-6 lg:p-8 space-y-6 max-w-7xl mx-auto">
      <div className="border-b border-slate-200 pb-4">
        <h1 className="text-3xl font-bold text-slate-900 mb-2">Settings</h1>
        <p className="text-slate-650">Manage profile parameters, notifications, and ledger connections.</p>
      </div>
      <Card className="p-12 text-center border border-slate-200">
        <SettingsIcon className="w-12 h-12 text-slate-400 mx-auto mb-3 animate-spin-slow" />
        <p className="text-slate-700">Settings panel details coming soon...</p>
      </Card>
    </div>
  </LayoutWithSidebar>
)
