import React, { useState } from 'react'
import {
  Copy,
  ExternalLink,
  ChevronDown,
  Hash,
  Clock,
  CheckCircle,
  AlertCircle,
} from 'lucide-react'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, StatusBadge, Badge } from '../../components/UI'
import { useToggle } from '../../hooks/useCustom'
import { blockchainService } from '../../services/api'
import { useAsync } from '../../hooks/useCustom'
import { formatHash, formatDateTime } from '../../utils/helpers'

const BlockchainMonitor = () => {
  const [expandedTx, setExpandedTx] = useState(null)
  const [filter, setFilter] = useState('all')

  // Fetch blockchain transactions
  const transactions = useAsync(() => blockchainService.getTransactions())

  const filteredTxs = transactions.data?.filter((tx) => {
    if (filter === 'all') return true
    return tx.status.toLowerCase().includes(filter.toLowerCase())
  })

  const copyToClipboard = (text) => {
    navigator.clipboard.writeText(text)
    alert('Copied to clipboard!')
  }

  const TransactionCard = ({ tx }) => {
    const isExpanded = expandedTx === tx.id
    const statusIcon =
      tx.status === 'Committed' ? (
        <CheckCircle className="w-5 h-5 text-success-400" />
      ) : (
        <Clock className="w-5 h-5 text-warning-400" />
      )

    return (
      <Card className="overflow-hidden">
        <button
          onClick={() => setExpandedTx(isExpanded ? null : tx.id)}
          className="w-full p-6 hover:bg-slate-50/30 transition-colors text-left"
        >
          <div className="flex items-start gap-4">
            <div className="p-2 bg-brand-500/10 rounded-lg mt-1">
              {statusIcon}
            </div>

            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-3 mb-3 flex-wrap">
                <span className="font-mono text-sm text-brand-400 font-semibold">
                  {tx.id}
                </span>
                <StatusBadge status={tx.status} />
                {tx.notaryValidation && (
                  <Badge variant="success">Notary Verified</Badge>
                )}
              </div>

              <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Flow ID
                  </p>
                  <p className="text-slate-900 font-medium mt-1">{tx.flowId}</p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Node
                  </p>
                  <p className="text-slate-900 font-medium mt-1">{tx.nodeName}</p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Contract
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {tx.contractType}
                  </p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Time
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {formatDateTime(tx.timestamp)}
                  </p>
                </div>
              </div>
            </div>

            <ChevronDown
              className={`w-5 h-5 text-slate-400 flex-shrink-0 transition-transform ${
                isExpanded ? 'rotate-180' : ''
              }`}
            />
          </div>
        </button>

        {/* Expanded Details */}
        {isExpanded && (
          <div className="bg-slate-50/30 border-t border-slate-100 p-6">
            <div className="space-y-6">
              {/* Hash */}
              <div>
                <h4 className="text-sm font-semibold text-slate-900 mb-3">
                  Transaction Hash
                </h4>
                <div className="flex items-center gap-2 p-3 bg-white rounded-lg font-mono text-sm text-brand-400 break-all">
                  <Hash className="w-4 h-4 flex-shrink-0" />
                  {tx.hash}
                  <button
                    onClick={() => copyToClipboard(tx.hash)}
                    className="p-1 hover:bg-slate-100 rounded ml-auto flex-shrink-0"
                  >
                    <Copy className="w-4 h-4" />
                  </button>
                </div>
              </div>

              {/* Transaction Details Grid */}
              <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Status
                  </p>
                  <p className="text-slate-900 font-medium mt-2">{tx.status}</p>
                </div>
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Flow ID
                  </p>
                  <p className="text-slate-900 font-medium mt-2">{tx.flowId}</p>
                </div>
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Node Name
                  </p>
                  <p className="text-slate-900 font-medium mt-2">{tx.nodeName}</p>
                </div>
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Contract Type
                  </p>
                  <p className="text-slate-900 font-medium mt-2">
                    {tx.contractType}
                  </p>
                </div>
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Timestamp
                  </p>
                  <p className="text-slate-900 font-medium mt-2 text-sm">
                    {formatDateTime(tx.timestamp)}
                  </p>
                </div>
                <div className="p-4 bg-white rounded-lg">
                  <p className="text-xs text-slate-500 uppercase tracking-wider">
                    Notary
                  </p>
                  <p className="text-slate-900 font-medium mt-2">
                    {tx.notaryValidation ? '✓ Validated' : '✗ Pending'}
                  </p>
                </div>
              </div>

              {/* Actions */}
              <div className="flex gap-3 pt-4 border-t border-slate-700">
                <Button variant="secondary" size="sm" className="gap-2">
                  <ExternalLink className="w-4 h-4" />
                  View on Ledger
                </Button>
                <Button variant="secondary" size="sm">
                  View State Details
                </Button>
              </div>
            </div>
          </div>
        )}
      </Card>
    )
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Blockchain Transaction Monitor
          </h1>
          <p className="text-slate-600">
            Monitor all Corda ledger transactions and smart contract executions
          </p>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          <Card className="p-6">
            <p className="text-sm text-slate-500 mb-2">Total Transactions</p>
            <p className="text-3xl font-bold text-slate-900">
              {transactions.data?.length || 0}
            </p>
            <p className="text-xs text-success-400 mt-2">↑ 12.5% this week</p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-500 mb-2">Committed</p>
            <p className="text-3xl font-bold text-success-400">
              {transactions.data?.filter((t) => t.status === 'Committed').length ||
                0}
            </p>
            <p className="text-xs text-slate-500 mt-2">Finalized on ledger</p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-500 mb-2">Pending Validation</p>
            <p className="text-3xl font-bold text-warning-400">
              {transactions.data?.filter((t) =>
                t.status.includes('Pending')
              ).length || 0}
            </p>
            <p className="text-xs text-slate-500 mt-2">Awaiting notary</p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-500 mb-2">Notary Validated</p>
            <p className="text-3xl font-bold text-slate-900">
              {transactions.data?.filter((t) => t.notaryValidation).length || 0}
            </p>
            <p className="text-xs text-slate-500 mt-2">Cryptographically verified</p>
          </Card>
        </div>

        {/* Filters */}
        <Card className="p-6">
          <div className="flex flex-wrap gap-3">
            {['all', 'Committed', 'Pending Validation'].map((status) => (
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

        {/* Transaction List */}
        <div className="space-y-4">
          <div>
            <h2 className="text-lg font-semibold text-slate-50 mb-4">
              Recent Transactions
            </h2>
          </div>

          {filteredTxs?.map((tx) => (
            <TransactionCard key={tx.id} tx={tx} />
          ))}

          {!filteredTxs || filteredTxs.length === 0 && (
            <Card className="p-12 text-center">
              <AlertCircle className="w-12 h-12 text-slate-600 mx-auto mb-4" />
              <p className="text-slate-400">No transactions found</p>
            </Card>
          )}
        </div>

        {/* Legend */}
        <Card className="p-6">
          <h3 className="font-semibold text-slate-50 mb-4">Transaction Status Legend</h3>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-sm">
            <div className="flex items-center gap-3">
              <div className="w-3 h-3 rounded-full bg-success-500" />
              <div>
                <p className="font-medium text-slate-50">Committed</p>
                <p className="text-xs text-slate-500">
                  Finalized on Corda ledger
                </p>
              </div>
            </div>
            <div className="flex items-center gap-3">
              <div className="w-3 h-3 rounded-full bg-warning-500" />
              <div>
                <p className="font-medium text-slate-50">Pending Validation</p>
                <p className="text-xs text-slate-500">Awaiting notary sign-off</p>
              </div>
            </div>
            <div className="flex items-center gap-3">
              <div className="w-3 h-3 rounded-full bg-brand-500" />
              <div>
                <p className="font-medium text-slate-50">Notary Verified</p>
                <p className="text-xs text-slate-500">
                  Cryptographically signed
                </p>
              </div>
            </div>
          </div>
        </Card>
      </div>
    </LayoutWithSidebar>
  )
}

export default BlockchainMonitor
