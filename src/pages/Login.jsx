import React, { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { motion } from 'framer-motion'
import { AlertCircle, Eye, EyeOff, Mail, Lock, Shield } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { Button, Input, Alert } from '../components/UI'

const roles = [
  { id: 'Importer', label: 'Importer', description: 'Import goods and manage trades' },
  { id: 'Exporter', label: 'Exporter', description: 'Export goods and fulfill orders' },
  {
    id: 'Bank Officer',
    label: 'Bank Officer',
    description: 'Approve transactions and settlements',
  },
  {
    id: 'Shipping Agency',
    label: 'Shipping Agency',
    description: 'Manage shipments and logistics',
  },
  { id: 'Admin', label: 'Admin', description: 'System administration' },
]

const Login = () => {
  const navigate = useNavigate()
  const { login } = useAuth()

  const [email, setEmail] = useState('john@hsbc.com')
  const [password, setPassword] = useState('password123')
  const [selectedRole, setSelectedRole] = useState('Bank Officer')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)

    try {
      // Basic validation
      if (!email || !password) {
        setError('Please fill in all fields')
        return
      }

      // Mock login
      await login(email, password, selectedRole)
      navigate('/dashboard')
    } catch (err) {
      setError('Invalid credentials. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  const containerVariants = {
    hidden: { opacity: 0 },
    visible: {
      opacity: 1,
      transition: { staggerChildren: 0.1 },
    },
  }

  const itemVariants = {
    hidden: { opacity: 0, y: 20 },
    visible: { opacity: 1, y: 0, transition: { duration: 0.5 } },
  }

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      {/* Background gradient */}
      <div className="absolute inset-0 overflow-hidden">
        <div className="absolute -top-40 -right-40 w-80 h-80 bg-brand-600/10 rounded-full blur-3xl" />
        <div className="absolute -bottom-40 -left-40 w-80 h-80 bg-brand-600/5 rounded-full blur-3xl" />
      </div>

      <motion.div
        className="w-full max-w-2xl relative z-10"
        variants={containerVariants}
        initial="hidden"
        animate="visible"
      >
        {/* Logo */}
        <motion.div className="text-center mb-8" variants={itemVariants}>
          <div className="flex items-center justify-center gap-2 mb-4">
            <Shield className="w-8 h-8 text-accent-600" />
            <span className="text-2xl font-bold text-slate-900">CorVault</span>
          </div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Trade Finance Platform
          </h1>
          <p className="text-slate-600">Blockchain-powered interbank settlement</p>
        </motion.div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {/* Left Column - Form */}
          <motion.div className="lg:col-span-1" variants={itemVariants}>
            <div className="bg-white border border-slate-100 rounded-2xl p-8 shadow-lg">
              <h2 className="text-2xl font-bold text-slate-900 mb-6">Login</h2>

              {error && (
                <Alert
                  variant="danger"
                  title="Login Error"
                  className="mb-6"
                  onClose={() => setError('')}
                >
                  {error}
                </Alert>
              )}

              <form onSubmit={handleSubmit} className="space-y-5">
                  <Input
                  label="Email Address"
                  type="email"
                  placeholder="john@hsbc.com"
                  icon={Mail}
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="bg-white text-slate-900 placeholder-slate-400 border border-slate-200"
                />

                <div className="relative">
                  <Input
                    label="Password"
                    type={showPassword ? 'text' : 'password'}
                    placeholder="••••••••"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-4 top-11 text-slate-500 hover:text-slate-700"
                  >
                    {showPassword ? (
                      <EyeOff className="w-5 h-5" />
                    ) : (
                      <Eye className="w-5 h-5" />
                    )}
                  </button>
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-3">
                    Select Role
                  </label>
                  <div className="space-y-2">
                    {roles.map((role) => (
                      <label
                        key={role.id}
                        className="flex items-center p-3 border border-slate-200 rounded-lg cursor-pointer hover:bg-slate-50 transition-colors"
                      >
                        <input
                          type="radio"
                          name="role"
                          value={role.id}
                          checked={selectedRole === role.id}
                          onChange={(e) => setSelectedRole(e.target.value)}
                          className="w-4 h-4"
                        />
                        <div className="ml-3 flex-1">
                          <p className="text-sm font-medium text-slate-900">
                            {role.label}
                          </p>
                          <p className="text-xs text-slate-500">
                            {role.description}
                          </p>
                        </div>
                      </label>
                    ))}
                  </div>
                </div>

                <Button
                  variant="primary"
                  size="lg"
                  className="w-full"
                  isLoading={loading}
                  type="submit"
                >
                  Sign In
                </Button>
              </form>

              <div className="mt-6 pt-6 border-t border-slate-100">
                <p className="text-center text-sm text-slate-500">
                  Don't have an account?{' '}
                  <Link
                    to="/register"
                    className="text-brand-400 hover:text-brand-300 font-medium"
                  >
                    Create one
                  </Link>
                </p>
              </div>

              <div className="mt-4 text-center">
                <Link
                  to="/forgot-password"
                  className="text-sm text-slate-500 hover:text-slate-700"
                >
                  Forgot your password?
                </Link>
              </div>
            </div>
          </motion.div>

          {/* Right Column - Info */}
          <motion.div className="lg:col-span-1" variants={itemVariants}>
            <div className="space-y-6">
              {[
                {
                  icon: '🔐',
                  title: 'Secure & Encrypted',
                  description: 'Enterprise-grade security with end-to-end encryption',
                },
                {
                  icon: '⚡',
                  title: 'Lightning Fast',
                  description: 'Instant settlement and real-time transaction tracking',
                },
                {
                  icon: '🔗',
                  title: 'Blockchain Verified',
                  description: 'All transactions verified on Corda ledger',
                },
                {
                  icon: '📊',
                  title: 'Full Transparency',
                  description: 'Complete audit trail and transaction history',
                },
              ].map((feature, idx) => (
                <motion.div
                  key={idx}
                  className="flex gap-4 p-4 rounded-xl bg-white border border-slate-100 hover:border-accent-200 transition-colors shadow-sm"
                  whileHover={{ translateX: 8 }}
                >
                  <span className="text-3xl flex-shrink-0">{feature.icon}</span>
                  <div>
                    <h3 className="font-semibold text-slate-900 mb-1">
                      {feature.title}
                    </h3>
                    <p className="text-sm text-slate-500">
                      {feature.description}
                    </p>
                  </div>
                </motion.div>
              ))}

              {/* Demo Credentials */}
              <div className="p-4 rounded-xl bg-accent-50 border border-accent-100">
                <h3 className="font-semibold text-accent-600 mb-3 flex items-center gap-2">
                  <AlertCircle className="w-4 h-4" />
                  Demo Credentials
                </h3>
                <div className="space-y-2 text-sm text-slate-700">
                  <p>
                    <span className="text-slate-500">Email:</span> john@hsbc.com
                  </p>
                  <p>
                    <span className="text-slate-500">Password:</span> password123
                  </p>
                  <p className="text-xs text-slate-500 mt-3">
                    ℹ️ Use demo credentials to explore the platform
                  </p>
                </div>
              </div>
            </div>
          </motion.div>
        </div>
      </motion.div>
    </div>
  )
}

export default Login
