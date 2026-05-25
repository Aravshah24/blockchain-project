import React, { useState } from 'react'
import { Search, Download, Filter } from 'lucide-react'
import { LayoutWithSidebar } from '../components/Layout'
import { Card, Input, Button, StatusBadge } from '../components/UI'
import { auditService } from '../services/api'
import { useAsync } from '../hooks/useCustom'
import { formatDateTime } from '../utils/helpers'

const AuditLogs = () => {
  const [searchTerm, setSearchTerm] = useState('')

  // Fetch audit logs
  const logs = useAsync(() => auditService.getLogs())

  const filteredLogs = logs.data?.filter(
    (log) =>
      log.action.toLowerCase().includes(searchTerm.toLowerCase()) ||
      log.user.toLowerCase().includes(searchTerm.toLowerCase()) ||
      log.entity.toLowerCase().includes(searchTerm.toLowerCase())
  )

  const handleExport = async () => {
    const result = await auditService.exportLogs({})
    alert(`Exported ${result.data.recordCount} logs to ${result.data.fileName}`)
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold text-slate-900 mb-2">
              Audit Logs
            </h1>
            <p className="text-slate-400">
              Immutable activity history and transaction traceability
            </p>
          </div>
          <Button variant="primary" onClick={handleExport} className="gap-2">
            <Download className="w-4 h-4" />
            Export
          </Button>
        </div>

        {/* Search and Filters */}
        <Card className="p-6 space-y-4">
          <Input
            placeholder="Search by action, user, or entity..."
            icon={Search}
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
          />
          <div className="flex gap-2">
            <Button variant="secondary" size="sm" className="gap-2">
              <Filter className="w-4 h-4" />
              Advanced Filters
            </Button>
          </div>
        </Card>

        {/* Logs Table */}
        <Card className="p-6 overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full">
              <thead>
                <tr className="border-b border-slate-800">
                  <th className="table-header">Timestamp</th>
                  <th className="table-header">Action</th>
                  <th className="table-header">User</th>
                  <th className="table-header">Entity</th>
                  <th className="table-header">Status</th>
                  <th className="table-header">Details</th>
                </tr>
              </thead>
              <tbody>
                {filteredLogs?.map((log) => (
                  <tr
                    key={log.id}
                    className="border-b border-slate-100 hover:bg-slate-50/30 transition-colors"
                  >
                    <td className="table-cell text-sm">
                      {formatDateTime(log.timestamp)}
                    </td>
                    <td className="table-cell font-medium text-slate-900">
                      {log.action}
                    </td>
                    <td className="table-cell text-slate-300">{log.user}</td>
                    <td className="table-cell">
                      <span className="font-mono text-sm text-brand-400">
                        {log.entity}
                      </span>
                    </td>
                    <td className="table-cell">
                      <StatusBadge status={log.status} />
                    </td>
                    <td className="table-cell text-slate-400 text-sm max-w-xs truncate">
                      {log.details}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
          <Card className="p-6">
            <p className="text-sm text-slate-400 mb-2">Total Logs</p>
            <p className="text-3xl font-bold text-slate-900">
              {logs.data?.length || 0}
            </p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-400 mb-2">Successful Actions</p>
            <p className="text-3xl font-bold text-success-400">
              {logs.data?.filter((l) => l.status === 'Success').length || 0}
            </p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-400 mb-2">Failed Actions</p>
            <p className="text-3xl font-bold text-danger-400">0</p>
          </Card>
          <Card className="p-6">
            <p className="text-sm text-slate-400 mb-2">Users Active Today</p>
            <p className="text-3xl font-bold text-slate-900">
              {new Set(logs.data?.map((l) => l.user)).size || 0}
            </p>
          </Card>
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default AuditLogs
