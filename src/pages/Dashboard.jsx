import React, { useState } from 'react'
import {
  LineChart,
  Line,
  AreaChart,
  Area,
  BarChart,
  Bar,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from 'recharts'
import {
  TrendingUp,
  TrendingDown,
  AlertCircle,
  CheckCircle,
  Clock,
  ArrowRight,
} from 'lucide-react'
import { LayoutWithSidebar } from '../components/Layout'
import { Card, Badge, StatusBadge, Divider } from '../components/UI'
import { dashboardService, blockchainService } from '../services/api'
import { useAsync } from '../hooks/useCustom'
import { formatCurrency, formatNumber, formatRelativeTime } from '../utils/helpers'

const Dashboard = () => {
  const [selectedMetric, setSelectedMetric] = useState('transactions')

  // Fetch dashboard data
  const stats = useAsync(() => dashboardService.getStats())
  const transactions = useAsync(() => dashboardService.getTransactionHistory())
  const activities = useAsync(() => dashboardService.getActivities())
  const charts = useAsync(() => dashboardService.getChartData())
  const blockchain = useAsync(() => blockchainService.getTransactions())

  const StatCard = ({ title, value, change, trend, icon: Icon }) => {
    const isPositive = trend === 'up'

    return (
      <Card className="p-6">
        <div className="flex items-start justify-between mb-4">
          <div>
            <p className="text-sm font-medium text-slate-400 mb-1">{title}</p>
            <h3 className="text-3xl font-bold text-slate-900">{value}</h3>
          </div>
          <div className="p-3 bg-brand-500/10 rounded-lg">
            <Icon className="w-6 h-6 text-brand-400" />
          </div>
        </div>
        <div className="flex items-center gap-2">
          {isPositive ? (
            <TrendingUp className="w-4 h-4 text-success-400" />
          ) : (
            <TrendingDown className="w-4 h-4 text-danger-400" />
          )}
          <span
            className={`text-sm font-medium ${
              isPositive ? 'text-success-400' : 'text-danger-400'
            }`}
          >
            {change}%
          </span>
          <span className="text-xs text-slate-500">vs last month</span>
        </div>
      </Card>
    )
  }

  const COLORS = ['#6366f1', '#818cf8', '#a5b4fc', '#c7d2fe', '#e0e7ff']

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-8">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">Dashboard</h1>
          <p className="text-slate-600">
            Welcome back! Here's your trading and settlement overview.
          </p>
        </div>

        {/* Key Metrics */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <StatCard
            title="Active Trade Contracts"
            value={stats.data?.activeTradeContracts?.value || 0}
            change={stats.data?.activeTradeContracts?.change}
            trend={stats.data?.activeTradeContracts?.trend}
            icon={AlertCircle}
          />
          <StatCard
            title="Pending Approvals"
            value={stats.data?.pendingApprovals?.value || 0}
            change={stats.data?.pendingApprovals?.change}
            trend={stats.data?.pendingApprovals?.trend}
            icon={Clock}
          />
          <StatCard
            title="Total Transactions"
            value={formatNumber(stats.data?.totalTransactions?.value || 0)}
            change={stats.data?.totalTransactions?.change}
            trend={stats.data?.totalTransactions?.trend}
            icon={ArrowRight}
          />
          <StatCard
            title="Active LoCs"
            value={stats.data?.activeLettersOfCredit?.value || 0}
            change={stats.data?.activeLettersOfCredit?.change}
            trend={stats.data?.activeLettersOfCredit?.trend}
            icon={CheckCircle}
          />
        </div>

        {/* Charts Row 1 */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Monthly Transactions */}
          <Card className="p-6 lg:col-span-2">
            <div className="flex items-center justify-between mb-6">
              <div>
                <h3 className="text-lg font-semibold text-slate-900">
                  Monthly Transaction Volume
                </h3>
                <p className="text-sm text-slate-500 mt-1">
                  Transaction volume and value over time
                </p>
              </div>
            </div>
            {charts.data && (
              <ResponsiveContainer width="100%" height={300}>
                <AreaChart data={charts.data.monthlyTransactions}>
                  <defs>
                    <linearGradient id="colorVolume" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#6366f1" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#6366f1" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="month" stroke="#94a3b8" />
                  <YAxis stroke="#94a3b8" />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#ffffff',
                      border: '1px solid #e2e8f0',
                      borderRadius: '8px',
                      color: '#0f172a',
                    }}
                  />
                  <Area
                    type="monotone"
                    dataKey="volume"
                    stroke="#6366f1"
                    fill="url(#colorVolume)"
                    name="Transactions"
                  />
                </AreaChart>
              </ResponsiveContainer>
            )}
          </Card>

          {/* Trade Categories Pie */}
          <Card className="p-6">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">
              Trade Categories
            </h3>
            {charts.data && (
              <ResponsiveContainer width="100%" height={300}>
                <PieChart>
                  <Pie
                    data={charts.data.tradeCategories}
                    cx="50%"
                    cy="50%"
                    labelLine={false}
                    label={({ category, percent }) =>
                      `${category} ${(percent * 100).toFixed(0)}%`
                    }
                    outerRadius={80}
                    fill="#8884d8"
                    dataKey="value"
                  >
                    {COLORS.map((color, index) => (
                      <Cell key={`cell-${index}`} fill={color} />
                    ))}
                  </Pie>
                  <Tooltip />
                </PieChart>
              </ResponsiveContainer>
            )}
          </Card>
        </div>

        {/* Charts Row 2 */}
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Settlement Trends */}
          <Card className="p-6">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">
              Settlement Trends
            </h3>
            {charts.data && (
              <ResponsiveContainer width="100%" height={300}>
                <BarChart data={charts.data.settlementTrends}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="date" stroke="#94a3b8" />
                  <YAxis stroke="#94a3b8" />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#ffffff',
                      border: '1px solid #e2e8f0',
                      borderRadius: '8px',
                      color: '#0f172a',
                    }}
                  />
                  <Legend />
                  <Bar dataKey="settled" fill="#22c55e" name="Settled" />
                  <Bar dataKey="pending" fill="#eab308" name="Pending" />
                </BarChart>
              </ResponsiveContainer>
            )}
          </Card>

          {/* Fraud Detection */}
          <Card className="p-6">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">
              Fraud Detection Trends
            </h3>
            {charts.data && (
              <ResponsiveContainer width="100%" height={300}>
                <LineChart data={charts.data.fraudDetection}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="week" stroke="#94a3b8" />
                  <YAxis stroke="#94a3b8" />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: '#ffffff',
                      border: '1px solid #e2e8f0',
                      borderRadius: '8px',
                      color: '#0f172a',
                    }}
                  />
                  <Legend />
                  <Line
                    type="monotone"
                    dataKey="detected"
                    stroke="#ef4444"
                    name="Detected"
                  />
                  <Line
                    type="monotone"
                    dataKey="prevented"
                    stroke="#22c55e"
                    name="Prevented"
                  />
                </LineChart>
              </ResponsiveContainer>
            )}
          </Card>
        </div>

        {/* Recent Transactions and Activities */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Recent Transactions */}
          <Card className="lg:col-span-2 p-6">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">
              Recent Transactions
            </h3>
            <div className="space-y-4">
              {transactions.data?.map((tx, idx) => (
                <div key={idx} className="flex items-start justify-between pb-4 last:pb-0 border-b border-slate-100 last:border-0">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 mb-1">
                      <h4 className="font-medium text-slate-900">{tx.type}</h4>
                      <StatusBadge status={tx.status} />
                    </div>
                    <p className="text-sm text-slate-500">{tx.counterparty}</p>
                    <p className="text-xs text-slate-500 mt-1">
                      {formatRelativeTime(tx.timestamp)}
                    </p>
                  </div>
                  <div className="text-right">
                    <p className="font-semibold text-slate-900">{tx.amount}</p>
                    <p className="text-xs text-slate-500">{tx.bank}</p>
                  </div>
                </div>
              ))}
            </div>
          </Card>

          {/* Recent Activities */}
          <Card className="p-6">
            <h3 className="text-lg font-semibold text-slate-900 mb-6">
              Recent Activities
            </h3>
            <div className="space-y-4">
              {activities.data?.map((activity) => (
                <div key={activity.id} className="flex gap-3">
                  <div className={`p-2 rounded-lg bg-${activity.color}-500/10`}>
                    <activity.icon className={`w-4 h-4 text-${activity.color}-400`} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-sm font-medium text-slate-900">
                      {activity.action}
                    </p>
                    <p className="text-xs text-slate-400 mt-0.5 truncate">
                      {activity.description}
                    </p>
                    <p className="text-xs text-slate-500 mt-1">
                      {activity.timestamp}
                    </p>
                  </div>
                </div>
              ))}
            </div>
          </Card>
        </div>

        {/* Blockchain Transactions */}
        <Card className="p-6">
          <h3 className="text-lg font-semibold text-slate-900 mb-6">
            Latest Blockchain Transactions
          </h3>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-slate-100">
                  <th className="table-header">Hash</th>
                  <th className="table-header">Flow ID</th>
                  <th className="table-header">Node</th>
                  <th className="table-header">Contract Type</th>
                  <th className="table-header">Status</th>
                </tr>
              </thead>
              <tbody>
                {blockchain.data?.slice(0, 5).map((tx) => (
                  <tr key={tx.id} className="hover:bg-slate-50/50 transition-colors">
                    <td className="table-cell">
                      <span className="font-mono text-xs text-brand-400">
                        {tx.hash.substring(0, 12)}...
                      </span>
                    </td>
                    <td className="table-cell text-slate-700">{tx.flowId}</td>
                    <td className="table-cell text-slate-700">{tx.nodeName}</td>
                    <td className="table-cell text-slate-700">
                      {tx.contractType}
                    </td>
                    <td className="table-cell">
                      <StatusBadge status={tx.status} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      </div>
    </LayoutWithSidebar>
  )
}

export default Dashboard
