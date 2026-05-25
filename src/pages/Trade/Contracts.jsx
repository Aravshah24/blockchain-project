import React, { useState } from 'react'
import { Plus, Eye, Edit2, Check, X } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, StatusBadge, ProgressBar, Badge } from '../../components/UI'
import { tradeService } from '../../services/api'
import { useAsync } from '../../hooks/useCustom'
import { formatDate, formatCurrency } from '../../utils/helpers'

const TradeContracts = () => {
  const navigate = useNavigate()
  const [filter, setFilter] = useState('all')

  // Fetch trade contracts
  const trades = useAsync(() => tradeService.getTrades())

  const handleApprove = async (id) => {
    try {
      await tradeService.approveTrade(id)
      alert('Trade contract approved successfully!')
      trades.execute()
    } catch (error) {
      console.error('Error approving trade:', error)
    }
  }

  const handleReject = async (id) => {
    const reason = prompt('Enter rejection reason:')
    if (reason) {
      try {
        await tradeService.rejectTrade(id, reason)
        alert('Trade contract rejected')
        trades.execute()
      } catch (error) {
        console.error('Error rejecting trade:', error)
      }
    }
  }

  const filteredTrades = trades.data?.filter((trade) => {
    if (filter === 'all') return true
    return trade.status.toLowerCase().includes(filter.toLowerCase())
  })

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-slate-900 mb-2">
              Trade Contracts
            </h1>
            <p className="text-slate-400">
              Manage and monitor all trade finance contracts
            </p>
          </div>
          <Button
            variant="primary"
            onClick={() => navigate('/trade/create')}
            className="gap-2"
          >
            <Plus className="w-4 h-4" />
            New Contract
          </Button>
        </div>

        {/* Filters */}
        <Card className="p-6">
          <div className="flex flex-wrap gap-3">
            {['all', 'Active', 'Pending Approval', 'Processing'].map((status) => (
              <button
                key={status}
                onClick={() => setFilter(status)}
                className={`px-4 py-2 rounded-lg transition-colors ${
                  filter === status
                    ? 'bg-brand-600 text-white'
                    : 'bg-slate-50 text-slate-700 hover:bg-slate-100'
                }`}
              >
                {status.charAt(0).toUpperCase() + status.slice(1)}
              </button>
            ))}
          </div>
        </Card>

        {/* Contracts Table */}
        <Card className="p-6 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-800">
                  <th className="table-header">Contract ID</th>
                  <th className="table-header">Importer</th>
                  <th className="table-header">Exporter</th>
                  <th className="table-header">Value</th>
                  <th className="table-header">Status</th>
                  <th className="table-header">Progress</th>
                  <th className="table-header">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredTrades?.map((trade) => (
                  <tr
                      key={trade.id}
                      className="border-b border-slate-100 hover:bg-slate-50/30 transition-colors"
                    >
                    <td className="table-cell">
                      <span className="font-mono text-brand-400 font-medium">
                        {trade.id}
                      </span>
                    </td>
                    <td className="table-cell text-slate-700">
                      {trade.importer}
                    </td>
                    <td className="table-cell text-slate-700">
                      {trade.exporter}
                    </td>
                    <td className="table-cell font-semibold text-slate-900">
                      {trade.shipmentValue}
                    </td>
                    <td className="table-cell">
                      <StatusBadge status={trade.status} />
                    </td>
                    <td className="table-cell">
                      <div className="flex items-center gap-2">
                        <ProgressBar value={trade.progress} max={100} />
                        <span className="text-xs text-slate-500 font-medium">
                          {trade.progress}%
                        </span>
                      </div>
                    </td>
                    <td className="table-cell">
                      <div className="flex items-center gap-2">
                        <button
                          onClick={() => navigate(`/trade/contracts/${trade.id}`)}
                          className="p-2 hover:bg-slate-100 rounded-lg text-slate-700 transition-colors"
                          title="View"
                        >
                          <Eye className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() => navigate(`/trade/edit/${trade.id}`)}
                          className="p-2 hover:bg-slate-100 rounded-lg text-slate-700 transition-colors"
                          title="Edit"
                        >
                          <Edit2 className="w-4 h-4" />
                        </button>
                        {trade.status === 'Pending Approval' && (
                          <>
                            <button
                              onClick={() => handleApprove(trade.id)}
                              className="p-2 hover:bg-success-600/20 rounded-lg text-success-400 transition-colors"
                              title="Approve"
                            >
                              <Check className="w-4 h-4" />
                            </button>
                            <button
                              onClick={() => handleReject(trade.id)}
                              className="p-2 hover:bg-danger-600/20 rounded-lg text-danger-400 transition-colors"
                              title="Reject"
                            >
                              <X className="w-4 h-4" />
                            </button>
                          </>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          {[
            { label: 'Total Contracts', value: filteredTrades?.length || 0 },
            {
              label: 'Total Value',
              value:
                filteredTrades?.reduce((sum, t) => {
                  const amount = parseInt(t.shipmentValue.replace(/[^\d]/g, ''))
                  return sum + amount
                }, 0) || 0,
            },
            {
              label: 'Active',
              value:
                filteredTrades?.filter((t) => t.status === 'Active').length || 0,
            },
            {
              label: 'Pending',
              value:
                filteredTrades?.filter((t) =>
                  t.status.includes('Pending')
                ).length || 0,
            },
          ].map((stat, idx) => (
            <Card key={idx} className="p-6">
              <p className="text-sm text-slate-500 mb-2">{stat.label}</p>
              <p className="text-2xl font-bold text-slate-900">
                {typeof stat.value === 'number' && stat.value > 1000
                  ? `$${(stat.value / 1000000).toFixed(2)}M`
                  : stat.value}
              </p>
            </Card>
          ))}
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default TradeContracts
