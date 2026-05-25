import React, { useState } from 'react'
import { AlertTriangle, TrendingUp, CheckCircle, Clock } from 'lucide-react'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, StatusBadge, Badge, ProgressBar } from '../../components/UI'
import { fraudService } from '../../services/api'
import { useAsync } from '../../hooks/useCustom'
import { formatDateTime, formatRelativeTime } from '../../utils/helpers'

const FraudDetection = () => {
  const [selectedAlert, setSelectedAlert] = useState(null)

  // Fetch fraud alerts
  const alerts = useAsync(() => fraudService.getAlerts())

  const severityColors = {
    critical: 'bg-danger-600/20 text-danger-300 border-danger-600/30',
    high: 'bg-warning-600/20 text-warning-300 border-warning-600/30',
    medium: 'bg-warning-500/20 text-warning-300 border-warning-500/30',
    low: 'bg-brand-500/20 text-brand-300 border-brand-500/30',
  }

  const getRiskColor = (score) => {
    if (score >= 80) return 'text-danger-400'
    if (score >= 60) return 'text-warning-400'
    if (score >= 40) return 'text-warning-300'
    return 'text-success-400'
  }

  const stats = [
    {
      label: 'Critical Alerts',
      value: alerts.data?.filter((a) => a.severity === 'critical').length || 0,
      icon: AlertTriangle,
      color: 'danger',
    },
    {
      label: 'Under Investigation',
      value:
        alerts.data?.filter((a) => a.status === 'Under Investigation').length ||
        0,
      icon: Clock,
      color: 'warning',
    },
    {
      label: 'Resolved',
      value: alerts.data?.filter((a) => a.status === 'Resolved').length || 0,
      icon: CheckCircle,
      color: 'success',
    },
    {
      label: 'Avg Risk Score',
      value:
        Math.round(
          (alerts.data?.reduce((sum, a) => sum + a.riskScore, 0) || 0) /
            (alerts.data?.length || 1)
        ) + '%',
      icon: TrendingUp,
      color: 'brand',
    },
  ]

  const handleInvestigate = (alertId) => {
    const notes = prompt('Add investigation notes:')
    if (notes) {
      fraudService.investigateAlert(alertId, notes).then(() => {
        alert('Alert marked for investigation')
        alerts.execute()
      })
    }
  }

  const handleResolve = (alertId) => {
    const resolution = prompt('Enter resolution:')
    if (resolution) {
      fraudService.resolveAlert(alertId, resolution).then(() => {
        alert('Alert resolved')
        alerts.execute()
      })
    }
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Fraud Detection Center
          </h1>
          <p className="text-slate-600">
            AI-powered fraud detection and risk analysis system
          </p>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {stats.map((stat, idx) => {
            const Icon = stat.icon
            const colorClasses = {
              danger: 'bg-danger-500/10 text-danger-400',
              warning: 'bg-warning-500/10 text-warning-400',
              success: 'bg-success-500/10 text-success-400',
              brand: 'bg-brand-500/10 text-brand-400',
            }

            return (
              <Card key={idx} className="p-6">
                <div className="flex items-start justify-between mb-4">
                  <div>
                    <p className="text-sm text-slate-500 mb-2">{stat.label}</p>
                    <h3 className="text-3xl font-bold text-slate-900">
                      {stat.value}
                    </h3>
                  </div>
                  <div className={`p-3 rounded-lg ${colorClasses[stat.color]}`}>
                    <Icon className="w-6 h-6" />
                  </div>
                </div>
              </Card>
            )
          })}
        </div>

        {/* Risk Score Distribution Chart */}
        <Card className="p-6">
          <h3 className="text-lg font-semibold text-slate-900 mb-6">
            Risk Distribution
          </h3>
          <div className="space-y-4">
            {[
              {
                range: 'Critical (80-100)',
                count:
                  alerts.data?.filter((a) => a.riskScore >= 80).length || 0,
                color: 'bg-danger-600',
              },
              {
                range: 'High (60-79)',
                count:
                  alerts.data?.filter(
                    (a) => a.riskScore >= 60 && a.riskScore < 80
                  ).length || 0,
                color: 'bg-warning-600',
              },
              {
                range: 'Medium (40-59)',
                count:
                  alerts.data?.filter(
                    (a) => a.riskScore >= 40 && a.riskScore < 60
                  ).length || 0,
                color: 'bg-warning-500',
              },
              {
                range: 'Low (0-39)',
                count:
                  alerts.data?.filter((a) => a.riskScore < 40).length || 0,
                color: 'bg-success-600',
              },
            ].map((item, idx) => (
              <div key={idx}>
                <div className="flex items-center justify-between mb-2">
                  <span className="text-sm font-medium text-slate-900">
                    {item.range}
                  </span>
                  <span className="text-sm text-slate-500">{item.count}</span>
                </div>
                <div className="h-2 bg-slate-200 rounded-full overflow-hidden">
                  <div
                    className={`h-full ${item.color}`}
                    style={{
                      width: `${
                        (item.count / (alerts.data?.length || 1)) * 100
                      }%`,
                    }}
                  />
                </div>
              </div>
            ))}
          </div>
        </Card>

        {/* Alerts List */}
        <div className="space-y-4">
          <h2 className="text-lg font-semibold text-slate-900">Active Alerts</h2>

          {alerts.data?.map((alert) => (
            <Card
              key={alert.id}
              className="p-6 hover:bg-slate-50/30 transition-colors cursor-pointer"
              onClick={() =>
                setSelectedAlert(selectedAlert === alert.id ? null : alert.id)
              }
            >
              {/* Alert Header */}
              <div className="flex items-start justify-between gap-4 mb-4">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-2 flex-wrap">
                    <AlertTriangle
                      className={`w-5 h-5 ${
                        alert.severity === 'critical'
                          ? 'text-danger-400'
                          : 'text-warning-400'
                      }`}
                    />
                    <h3 className="font-semibold text-slate-900">
                      {alert.type}
                    </h3>
                    <Badge
                      variant={
                        alert.severity === 'critical' ? 'danger' : 'warning'
                      }
                    >
                      {alert.severity.toUpperCase()}
                    </Badge>
                    <StatusBadge status={alert.status} />
                  </div>
                  <p className="text-slate-700 text-sm mb-3">
                    {alert.message}
                  </p>
                </div>

                {/* Risk Score */}
                <div className="text-right">
                  <div className="flex flex-col items-end gap-1">
                    <span
                      className={`text-2xl font-bold ${getRiskColor(
                        alert.riskScore
                      )}`}
                    >
                      {alert.riskScore}%
                    </span>
                    <span className="text-xs text-slate-500">Risk Score</span>
                  </div>
                </div>
              </div>

              {/* Risk Score Bar */}
              <ProgressBar value={alert.riskScore} max={100} />

              {/* Alert Details */}
              <div className="mt-4 pt-4 border-t border-slate-800 grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Invoice
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {alert.invoiceNumber}
                  </p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Amount
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {alert.amount}
                  </p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Detected
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {formatRelativeTime(alert.detectedAt)}
                  </p>
                </div>
                <div>
                  <p className="text-slate-500 text-xs uppercase tracking-wider">
                    Time
                  </p>
                  <p className="text-slate-900 font-medium mt-1">
                    {formatDateTime(alert.detectedAt)}
                  </p>
                </div>
              </div>

              {/* Expanded Actions */}
              {selectedAlert === alert.id && (
                <div className="mt-6 pt-6 border-t border-slate-100">
                  <div className="space-y-4">
                    <div>
                      <h4 className="font-semibold text-slate-900 mb-3">
                        Investigation Timeline
                      </h4>
                      <div className="space-y-2 text-sm text-slate-700">
                        <p>
                          • Alert triggered:{' '}
                          {formatDateTime(alert.detectedAt)}
                        </p>
                        <p>
                          • Current status: <strong>{alert.status}</strong>
                        </p>
                        <p>• Risk level: {alert.severity.toUpperCase()}</p>
                      </div>
                    </div>

                    <div className="flex gap-3 pt-4">
                      {alert.status !== 'Under Investigation' && (
                        <Button
                          variant="warning"
                          size="sm"
                          onClick={() => handleInvestigate(alert.id)}
                        >
                          Start Investigation
                        </Button>
                      )}
                      {alert.status !== 'Resolved' && (
                        <Button
                          variant="success"
                          size="sm"
                          onClick={() => handleResolve(alert.id)}
                        >
                          Mark Resolved
                        </Button>
                      )}
                      <Button variant="secondary" size="sm">
                        View Full Details
                      </Button>
                    </div>
                  </div>
                </div>
              )}
            </Card>
          ))}
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default FraudDetection
