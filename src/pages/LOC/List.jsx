import React, { useState } from 'react'
import { Plus, Eye, Check } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, StatusBadge, Badge } from '../../components/UI'
import { locService } from '../../services/api'
import { useAsync } from '../../hooks/useCustom'
import { formatDate } from '../../utils/helpers'
import { useAuth } from '../../context/AuthContext'

const LettersOfCredit = () => {
  const navigate = useNavigate()
  const { user } = useAuth()
  const [approvingLocId, setApprovingLocId] = useState(null)

  // Fetch LoCs
  const locs = useAsync(() => locService.getLOCs())

  const handleApprove = async (id) => {
    setApprovingLocId(id)
    try {
      await locService.approveLOC(id)
      alert('Letter of Credit approved successfully!')
      locs.execute()
    } catch (error) {
      console.error(error)
      alert(error.response?.data?.message || 'Failed to approve Letter of Credit')
    } finally {
      setApprovingLocId(null)
    }
  }

  const TimelineVisualization = ({ loc }) => {
    return (
      <div className="flex items-center gap-2 my-3">
        {(loc.timeline || []).map((step, idx) => (
          <React.Fragment key={idx}>
            <div className="flex flex-col items-center">
              <div
                className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-semibold ${
                  step.status === 'completed'
                    ? 'bg-success-500 text-white'
                    : step.status === 'pending'
                    ? 'bg-slate-700 text-slate-300'
                    : 'bg-brand-500 text-white'
                }`}
              >
                {step.status === 'completed' ? '✓' : idx + 1}
              </div>
              <span className="text-xs text-slate-500 mt-1 whitespace-nowrap">
                {step.step}
              </span>
            </div>
            {idx < (loc.timeline || []).length - 1 && (
              <div
                className={`flex-1 h-0.5 ${
                  step.status === 'completed'
                    ? 'bg-success-500'
                    : 'bg-slate-700'
                }`}
              />
            )}
          </React.Fragment>
        ))}
      </div>
    )
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-slate-900 mb-2">
              Letters of Credit
            </h1>
            <p className="text-slate-600">
              Create, approve, and verify letters of credit
            </p>
          </div>
          {(user?.role === 'ADMIN' || user?.role === 'IMPORTER') && (
            <Button
              variant="primary"
              onClick={() => navigate('/loc/create')}
              className="gap-2"
            >
              <Plus className="w-4 h-4" />
              New LoC
            </Button>
          )}
        </div>

        {/* LoC Cards */}
        <div className="space-y-4">
          {locs.data?.map((loc) => (
            <Card key={loc.id} className="p-6">
              <div className="flex items-start justify-between mb-4">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-2 flex-wrap">
                    <h3 className="text-lg font-semibold text-slate-900">
                      {loc.locNumber}
                    </h3>
                    <StatusBadge status={loc.status} />
                    <Badge variant="primary">{loc.amount}</Badge>
                  </div>
                  <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm mt-4">
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Applicant
                      </p>
                      <p className="text-slate-900 mt-1">{loc.applicant}</p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Beneficiary
                      </p>
                      <p className="text-slate-900 mt-1">{loc.beneficiary}</p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Issuing Bank
                      </p>
                      <p className="text-slate-900 mt-1">{loc.issuingBank}</p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Expiry
                      </p>
                      <p className="text-slate-900 mt-1">
                        {formatDate(loc.expiryDate)}
                      </p>
                    </div>
                  </div>
                </div>
              </div>

              {/* Timeline */}
              <div className="py-4 border-t border-slate-100">
                <h4 className="text-sm font-semibold text-slate-500 mb-3">
                  Approval Timeline
                </h4>
                <TimelineVisualization loc={loc} />
              </div>

              {/* Actions */}
              <div className="flex gap-3 mt-4 pt-4 border-t border-slate-800">
                <Button variant="secondary" size="sm" className="gap-2" onClick={() => navigate(`/trade/contracts/${loc.tradeId}`)}>
                  <Eye className="w-4 h-4" />
                  View Details
                </Button>
                {loc.status === 'Pending Approval' && (user?.role === 'BANK_OFFICER' || user?.role === 'ADMIN') && (
                  <Button 
                    variant="success" 
                    size="sm" 
                    className="gap-2" 
                    onClick={() => handleApprove(loc.id)}
                    isLoading={approvingLocId === loc.id}
                  >
                    <Check className="w-4 h-4" />
                    Approve
                  </Button>
                )}
              </div>
            </Card>
          ))}
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default LettersOfCredit
