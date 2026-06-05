import React, { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { FileText, Download, Upload, CheckCircle, AlertTriangle, ArrowRight, Shield, RefreshCw } from 'lucide-react'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, StatusBadge, ProgressBar, Badge } from '../../components/UI'
import { tradeService, profileService } from '../../services/api'
import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'

const TradeDetails = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [trade, setTrade] = useState(null)
  const [timeline, setTimeline] = useState([])
  const [documents, setDocuments] = useState([])
  const [userProfile, setUserProfile] = useState(null)
  const [importerProfile, setImporterProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState(false)
  
  // Shipment form state
  const [shipmentNo, setShipmentNo] = useState('')
  const [carrier, setCarrier] = useState('')
  const [origin, setOrigin] = useState('')
  const [destination, setDestination] = useState('')

  // Document upload state
  const [uploadFile, setUploadFile] = useState(null)
  const [docType, setDocType] = useState('INVOICE')

  const fetchData = async () => {
    try {
      setLoading(true)
      const tRes = await tradeService.getTradeById(id)
      setTrade(tRes.data)
      
      const timeRes = await tradeService.getTimeline(id)
      setTimeline(timeRes.data)

      const profileRes = await profileService.getProfile()
      setUserProfile(profileRes.data)

      // Fetch uploaded documents from backend
      const token = localStorage.getItem('accessToken')
      const docRes = await axios.get(`${API_BASE_URL}/documents/trade/${id}`, {
        headers: { Authorization: `Bearer ${token}` }
      })
      setDocuments(docRes.data.data || [])

      // If user is Bank Officer, load Importer's risk profile details for evaluation
      if (profileRes.data.role === 'BANK_OFFICER' || profileRes.data.role === 'ADMIN') {
        const usersRes = await axios.get(`${API_BASE_URL}/users`, {
          headers: { Authorization: `Bearer ${token}` }
        })
        const imp = usersRes.data.data.find(u => u.role === 'IMPORTER' && u.institution?.name === tRes.data.importer)
        setImporterProfile(imp)
      }
    } catch (error) {
      console.error('Error fetching trade details:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchData()
  }, [id])

  const handleAction = async (apiCall, successMsg) => {
    setActionLoading(true)
    try {
      await apiCall()
      alert(successMsg)
      fetchData()
    } catch (error) {
      console.error(error)
      alert(error.response?.data?.message || 'Action failed')
    } finally {
      setActionLoading(false)
    }
  }

  const handleFileUpload = async (e) => {
    e.preventDefault()
    if (!uploadFile) return
    const formData = new FormData()
    formData.append('file', uploadFile)
    formData.append('fileType', docType)
    formData.append('tradeId', id)

    try {
      setActionLoading(true)
      const token = localStorage.getItem('accessToken')
      await axios.post(`${API_BASE_URL}/documents/upload`, formData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'multipart/form-data'
        }
      })
      alert('Document uploaded successfully!')
      setUploadFile(null)
      fetchData()
    } catch (error) {
      console.error(error)
      alert('Failed to upload document')
    } finally {
      setActionLoading(false)
    }
  }

  const downloadDoc = (docId, fileName) => {
    const token = localStorage.getItem('accessToken')
    window.open(`${API_BASE_URL}/documents/${docId}/download?access_token=${token}`, '_blank')
  }

  if (loading) {
    return (
      <LayoutWithSidebar>
        <div className="p-8 text-center text-slate-500">Loading Trade Contract Details...</div>
      </LayoutWithSidebar>
    )
  }

  if (!trade) {
    return (
      <LayoutWithSidebar>
        <div className="p-8 text-center text-danger-500">Trade contract not found.</div>
      </LayoutWithSidebar>
    )
  }

  const statusLower = trade.status.toLowerCase()
  const role = userProfile?.role

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6 max-w-7xl mx-auto">
        {/* Header */}
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-slate-100 pb-5">
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-bold text-slate-900">{trade.id}</h1>
              <StatusBadge status={trade.status} />
            </div>
            <p className="text-slate-500 mt-1">{trade.productDetails} | Financing Bank: {trade.financingBank}</p>
          </div>
          <div className="flex items-center gap-3">
            <Button variant="secondary" onClick={() => navigate('/trade/contracts')}>Back to List</Button>
            <Button variant="outline" onClick={fetchData} className="gap-2">
              <RefreshCw className="w-4 h-4" /> Refresh
            </Button>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Main Details and Actions */}
          <div className="lg:col-span-2 space-y-6">
            <Card className="p-6 space-y-4">
              <h2 className="text-lg font-semibold text-slate-900 border-b border-slate-50 pb-2">Contract Information</h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                <div>
                  <span className="text-slate-400 block">Importer</span>
                  <span className="font-medium text-slate-800 text-base">{trade.importer}</span>
                </div>
                <div>
                  <span className="text-slate-400 block">Exporter</span>
                  <span className="font-medium text-slate-800 text-base">{trade.exporter}</span>
                </div>
                <div>
                  <span className="text-slate-400 block">Contract Value</span>
                  <span className="font-semibold text-slate-900 text-base">{trade.shipmentValue}</span>
                </div>
                <div>
                  <span className="text-slate-400 block">Deadline</span>
                  <span className="font-medium text-slate-800 text-base">{trade.shipmentDeadline}</span>
                </div>
                {trade.blockchainHash && (
                  <div className="md:col-span-2">
                    <span className="text-slate-400 block">Corda Ledger Tx Hash</span>
                    <span className="font-mono text-xs text-brand-600 break-all select-all">{trade.blockchainHash}</span>
                  </div>
                )}
              </div>
            </Card>

            {/* Interactive Sequential Workflow Section */}
            <Card className="p-6 border-brand-500/20 border">
              <h2 className="text-lg font-semibold text-slate-900 mb-3 flex items-center gap-2">
                <Shield className="w-5 h-5 text-brand-600" /> Action Required (Role: {role})
              </h2>

              {/* Status: CREATED -> Exporter approves */}
              {statusLower === 'created' && role === 'EXPORTER' && (
                <div className="space-y-3">
                  <p className="text-slate-600 text-sm">Review the trade agreement. You can approve to confirm shipment readiness or reject with reason.</p>
                  <div className="flex gap-3">
                    <Button variant="primary" onClick={() => handleAction(() => tradeService.approveTrade(id), 'Trade approved successfully!')} isLoading={actionLoading}>
                      Approve Trade
                    </Button>
                    <Button variant="danger" onClick={() => {
                      const r = prompt('Reason for rejection:');
                      if (r) handleAction(() => tradeService.rejectTrade(id, r), 'Trade rejected');
                    }}>
                      Reject
                    </Button>
                  </div>
                </div>
              )}

              {/* Status: TRADE_APPROVED -> Importer requests LoC */}
              {statusLower === 'trade approved' && role === 'IMPORTER' && (
                <div className="space-y-3">
                  <p className="text-slate-600 text-sm">The exporter has approved the trade. Please request a Letter of Credit from the financing bank ({trade.financingBank}) to secure the deal.</p>
                  <Button variant="primary" onClick={() => handleAction(() => tradeService.requestLoc(id), 'Letter of Credit requested!')} isLoading={actionLoading}>
                    Request Letter of Credit
                  </Button>
                </div>
              )}

              {/* Status: LOC_REQUESTED -> Bank officer issues LoC */}
              {statusLower === 'loc requested' && (role === 'BANK_OFFICER' || role === 'ADMIN') && (
                <div className="space-y-4">
                  <p className="text-slate-600 text-sm">Review the Letter of Credit request. Evaluate the importer's credit availability and KYC status before approval.</p>
                  
                  {/* Credit Evaluation Panel */}
                  {importerProfile && (
                    <div className="p-4 bg-slate-50 rounded-lg border border-slate-200 text-sm space-y-2">
                      <h3 className="font-semibold text-slate-900">Importer Risk Evaluation</h3>
                      <div className="grid grid-cols-2 gap-2">
                        <div>
                          <span className="text-slate-500">Credit Limit:</span>
                          <span className="font-semibold text-slate-800 ml-1">${importerProfile.creditLimit}</span>
                        </div>
                        <div>
                          <span className="text-slate-500">Credit Used:</span>
                          <span className="font-semibold text-slate-800 ml-1">${importerProfile.creditUsed}</span>
                        </div>
                        <div>
                          <span className="text-slate-500">KYC Status:</span>
                          <span className={`font-semibold ml-1 ${importerProfile.kycStatus === 'VERIFIED' ? 'text-success-600' : 'text-danger-600'}`}>
                            {importerProfile.kycStatus}
                          </span>
                        </div>
                        <div>
                          <span className="text-slate-500">Risk Score:</span>
                          <span className="font-semibold text-slate-800 ml-1">{importerProfile.riskScore}/100</span>
                        </div>
                      </div>
                    </div>
                  )}

                  <Button variant="primary" onClick={() => handleAction(() => tradeService.issueLoc(id), 'Letter of Credit issued successfully!')} isLoading={actionLoading}>
                    Issue Letter of Credit
                  </Button>
                </div>
              )}

              {/* Status: LOC_ISSUED -> Exporter ships goods */}
              {statusLower === 'loc issued' && role === 'EXPORTER' && (
                <div className="space-y-4">
                  <p className="text-slate-600 text-sm font-semibold">Input shipment tracking parameters to dispatch the cargo:</p>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    <input className="input-field text-sm" placeholder="Shipment Number (e.g. SHIP-009)" value={shipmentNo} onChange={e => setShipmentNo(e.target.value)} />
                    <input className="input-field text-sm" placeholder="Carrier (e.g. DHL)" value={carrier} onChange={e => setCarrier(e.target.value)} />
                    <input className="input-field text-sm" placeholder="Origin Port" value={origin} onChange={e => setOrigin(e.target.value)} />
                    <input className="input-field text-sm" placeholder="Destination Port" value={destination} onChange={e => setDestination(e.target.value)} />
                  </div>
                  <Button variant="primary" onClick={() => handleAction(() => tradeService.shipGoods(id, { shipmentNumber: shipmentNo, carrier, origin, destination }), 'Shipment created!')} isLoading={actionLoading}>
                    Ship Goods
                  </Button>
                </div>
              )}

              {/* Status: SHIPMENT_STARTED -> Shipping carrier confirms delivery */}
              {statusLower === 'shipment started' && (role === 'SHIPPING_AGENCY' || role === 'ADMIN') && (
                <div className="space-y-3">
                  <p className="text-slate-600 text-sm">Goods are in transit. Trigger delivery confirmation upon port arrival.</p>
                  <Button variant="primary" onClick={() => handleAction(() => tradeService.confirmDelivery(id), 'Delivery confirmed!')} isLoading={actionLoading}>
                    Confirm Delivery
                  </Button>
                </div>
              )}

              {/* Status: SHIPMENT_DELIVERED -> Bank releases settlement */}
              {statusLower === 'shipment delivered' && (role === 'BANK_OFFICER' || role === 'ADMIN') && (
                <div className="space-y-3">
                  <p className="text-slate-600 text-sm">Delivery confirmed. Release funds to settle the trade balance.</p>
                  <Button variant="primary" onClick={() => handleAction(() => tradeService.releaseSettlement(id), 'Settlement released!')} isLoading={actionLoading}>
                    Release Settlement
                  </Button>
                </div>
              )}

              {/* Status: SETTLEMENT_RELEASED -> Importer completes trade */}
              {statusLower === 'settlement released' && role === 'IMPORTER' && (
                <div className="space-y-3">
                  <p className="text-slate-600 text-sm">Funds settled. Close this trade contract.</p>
                  <Button variant="primary" onClick={() => handleAction(() => tradeService.completeTrade(id), 'Trade completed!')} isLoading={actionLoading}>
                    Mark Trade Completed
                  </Button>
                </div>
              )}

              {/* No actions for other states */}
              {(statusLower === 'completed' || statusLower === 'rejected') && (
                <p className="text-slate-500 text-sm">This trade contract is finalized. No further actions are required.</p>
              )}

              {/* Fallback for other users */}
              {!['created', 'trade approved', 'loc requested', 'loc issued', 'shipment started', 'shipment delivered', 'settlement released'].includes(statusLower) || 
               (statusLower === 'created' && role !== 'EXPORTER') ||
               (statusLower === 'trade approved' && role !== 'IMPORTER') ||
               (statusLower === 'loc requested' && role !== 'BANK_OFFICER' && role !== 'ADMIN') ||
               (statusLower === 'loc issued' && role !== 'EXPORTER') ||
               (statusLower === 'shipment started' && role !== 'SHIPPING_AGENCY' && role !== 'ADMIN') ||
               (statusLower === 'shipment delivered' && role !== 'BANK_OFFICER' && role !== 'ADMIN') ||
               (statusLower === 'settlement released' && role !== 'IMPORTER') ? (
                 <p className="text-slate-500 text-sm">Awaiting counterpart action to proceed to the next lifecycle step.</p>
               ) : null}
            </Card>

            {/* Bank Guarantee Assurance Panel */}
            {['loc issued', 'shipment started', 'shipment delivered', 'settlement released', 'completed'].includes(statusLower) && (
              <Card className="p-6 border-emerald-500/20 border bg-emerald-50/5 space-y-4">
                <h2 className="text-lg font-semibold text-emerald-900 flex items-center gap-2">
                  <Shield className="w-5 h-5 text-emerald-600" /> Irrevocable Bank Guarantee Assurance
                </h2>
                <p className="text-sm text-slate-600">
                  The Financing Bank (<strong>{trade.financingBank}</strong>) has approved and issued the Letter of Credit. Payment of <strong>{trade.shipmentValue} {trade.currency || 'USD'}</strong> is fully guaranteed and locked on the Corda ledger, to be released automatically upon compliance with shipment terms.
                </p>
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-sm bg-white p-4 rounded-lg border border-slate-100 shadow-sm">
                  <div>
                    <span className="text-slate-400 block">Guarantee Status</span>
                    <span className="font-bold text-emerald-600 flex items-center gap-1 mt-0.5">
                      <CheckCircle className="w-4 h-4 text-emerald-500" /> ISSUED & GUARANTEED
                    </span>
                  </div>
                  <div>
                    <span className="text-slate-400 block">Guaranteeing Bank</span>
                    <span className="font-semibold text-slate-800 block mt-0.5">{trade.financingBank}</span>
                  </div>
                  <div>
                    <span className="text-slate-400 block">Secured Value</span>
                    <span className="font-semibold text-slate-800 block mt-0.5">{trade.shipmentValue} {trade.currency || 'USD'}</span>
                  </div>
                </div>
              </Card>
            )}

            {/* Document Management Panel */}
            <Card className="p-6 space-y-4">
              <h2 className="text-lg font-semibold text-slate-900 border-b border-slate-50 pb-2">Document Management</h2>
              
              <form onSubmit={handleFileUpload} className="flex flex-wrap items-center gap-3 bg-slate-50 p-4 rounded-lg border border-slate-200">
                <select className="input-field text-sm w-36" value={docType} onChange={e => setDocType(e.target.value)}>
                  <option value="INVOICE">Invoice</option>
                  <option value="SHIPMENT_DOC">Bill of Lading</option>
                  <option value="LOC_DOC">LoC Draft</option>
                  <option value="OTHER">Other</option>
                </select>
                <input type="file" onChange={e => setUploadFile(e.target.files[0])} className="text-sm text-slate-600" />
                <Button type="submit" variant="primary" disabled={!uploadFile} className="gap-2">
                  <Upload className="w-4 h-4" /> Upload
                </Button>
              </form>

              {documents.length === 0 ? (
                <p className="text-slate-500 text-sm">No documents uploaded for this trade contract yet.</p>
              ) : (
                <div className="space-y-2">
                  {documents.map(doc => (
                    <div key={doc.id} className="flex items-center justify-between p-3 bg-white border border-slate-100 rounded-lg shadow-sm">
                      <div className="flex items-center gap-3">
                        <FileText className="w-5 h-5 text-slate-400" />
                        <div>
                          <span className="font-semibold text-slate-800 text-sm block">{doc.fileName}</span>
                          <span className="text-xs text-slate-500">{doc.fileType} | {(doc.fileSize / 1024).toFixed(1)} KB</span>
                        </div>
                      </div>
                      <button onClick={() => downloadDoc(doc.id, doc.fileName)} className="p-2 hover:bg-slate-50 text-slate-600 rounded-lg transition-colors">
                        <Download className="w-4 h-4" />
                      </button>
                    </div>
                  ))}
                </div>
              )}
            </Card>
          </div>

          {/* Timeline and Sidebar */}
          <div className="space-y-6">
            <Card className="p-6">
              <h2 className="text-lg font-semibold text-slate-900 border-b border-slate-50 pb-2 mb-4">Trade Timeline</h2>
              <div className="relative border-l-2 border-slate-200 ml-3 space-y-6">
                {timeline.map((step, idx) => (
                  <div key={idx} className="relative pl-6">
                    <div className={`absolute -left-1.5 top-1.5 w-3 h-3 rounded-full border-2 bg-white ${
                      step.status === 'COMPLETED' ? 'border-success-500 bg-success-500' :
                      step.status === 'FAILED' ? 'border-danger-500 bg-danger-500' : 'border-slate-300'
                    }`} />
                    <div>
                      <h3 className={`font-semibold text-sm ${step.status === 'COMPLETED' ? 'text-slate-950 font-bold' : 'text-slate-500'}`}>{step.step}</h3>
                      {step.timestamp && (
                        <span className="text-xs text-slate-400 block mt-0.5">
                          {new Date(step.timestamp).toLocaleString()}
                        </span>
                      )}
                      <Badge className="mt-1" variant={step.status === 'COMPLETED' ? 'success' : step.status === 'FAILED' ? 'danger' : 'secondary'}>
                        {step.status}
                      </Badge>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          </div>
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default TradeDetails
