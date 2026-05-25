import React, { useState } from 'react'
import { useNavigate, Link, useLocation } from 'react-router-dom'
import { motion, AnimatePresence } from 'framer-motion'
import {
  AlertCircle,
  Eye,
  EyeOff,
  Mail,
  Lock,
  Shield,
  Layers,
  Globe,
  Activity,
  Cpu,
  ArrowRight,
  CheckCircle2,
  Server,
  DollarSign,
  Briefcase,
  Truck,
  Users
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { Button, Input, Alert } from '../components/UI'

const rolesConfig = [
  {
    id: 'Importer',
    label: 'Importer',
    icon: Briefcase,
    color: 'from-blue-500 to-indigo-600',
    description: 'Create trade contracts, apply for Letters of Credit, and track shipping records.',
    demoEmail: 'importer@barclays.com',
    capabilities: ['Apply for Letter of Credit', 'Initiate Trade Contracts', 'Track Shipments']
  },
  {
    id: 'Exporter',
    label: 'Exporter',
    icon: DollarSign,
    color: 'from-emerald-500 to-teal-600',
    description: 'Fulfill shipments, upload invoice details, and request real-time financing settlement.',
    demoEmail: 'exporter@hsbc.com',
    capabilities: ['Request Invoice Financing', 'Upload Physical Shipments', 'Accept Trade Terms']
  },
  {
    id: 'Bank Officer',
    label: 'Bank Officer',
    icon: Shield,
    color: 'from-indigo-600 to-purple-700',
    description: 'Verify financial documents, authorize Letters of Credit, and approve interbank settlements.',
    demoEmail: 'john@hsbc.com',
    capabilities: ['Verify Risk & Fraud Alerts', 'Approve Settlements', 'Issue Letter of Credit']
  },
  {
    id: 'Shipping Agency',
    label: 'Shipping Agency',
    icon: Truck,
    color: 'from-amber-500 to-orange-600',
    description: 'Handle logistic operations, update real-time transit state, and sign cargo dispatches.',
    demoEmail: 'logistics@dhl.com',
    capabilities: ['Update Shipment Transit Status', 'Provide Carrier Proof', 'Verify Cargo Delivery']
  },
  {
    id: 'Admin',
    label: 'Admin',
    icon: Users,
    color: 'from-rose-500 to-red-600',
    description: 'Oversee network node status, manage platform users, and review comprehensive audit log records.',
    demoEmail: 'admin@corvault.com',
    capabilities: ['Comprehensive System Audit', 'Manage Network Members', 'Access All DLT Flows']
  }
]

const Landing = () => {
  const navigate = useNavigate()
  const location = useLocation()
  const { login, register, isAuthenticated } = useAuth()

  const [activeTab, setActiveTab] = useState(location.pathname === '/register' ? 'register' : 'login')
  const [email, setEmail] = useState('john@hsbc.com')
  const [password, setPassword] = useState('password123')
  const [fullName, setFullName] = useState('')
  const [institution, setInstitution] = useState('HSBC')
  const [selectedRole, setSelectedRole] = useState('Bank Officer')
  
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  // Interactive guide active card state
  const [hoveredRole, setHoveredRole] = useState('Bank Officer')

  const handleDemoQuickFill = (roleObj) => {
    setEmail(roleObj.demoEmail)
    setPassword('password123')
    setSelectedRole(roleObj.id)
    setHoveredRole(roleObj.id)
    setSuccess(`Loaded quick connection credentials for ${roleObj.label}!`)
    setTimeout(() => setSuccess(''), 3000)
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      if (!email || !password) {
        setError('Please fill in all standard credentials')
        setLoading(false)
        return
      }

      if (activeTab === 'login') {
        await login(email, password, selectedRole)
        setSuccess('Authentication success! Navigating to dashboard...')
        setTimeout(() => navigate('/dashboard'), 800)
      } else {
        if (!fullName || !institution) {
          setError('Full Name and Institution Name are required for registration')
          setLoading(false)
          return
        }
        await register(email, password, selectedRole, institution)
        setSuccess('Registration successful! Session initialized, opening dashboard...')
        setTimeout(() => navigate('/dashboard'), 1200)
      }
    } catch (err) {
      console.error(err)
      setError(
        err.response?.data?.message || 
        'Could not complete portal request. Please check credentials or try registering a new account.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-[#0a0f1d] text-slate-100 overflow-x-hidden font-sans relative">
      {/* Visual background ornaments */}
      <div className="absolute inset-0 z-0 overflow-hidden pointer-events-none">
        <div className="absolute top-[-20%] right-[-10%] w-[600px] h-[600px] bg-indigo-500/10 rounded-full blur-[160px]" />
        <div className="absolute bottom-[-10%] left-[-10%] w-[500px] h-[500px] bg-accent-500/5 rounded-full blur-[140px]" />
        <div className="absolute top-[40%] left-[30%] w-[300px] h-[300px] bg-brand-500/5 rounded-full blur-[120px]" />
      </div>

      {/* Header / Top Navigation */}
      <header className="relative z-10 max-w-7xl mx-auto px-6 h-20 flex items-center justify-between border-b border-slate-800/40">
        <div className="flex items-center gap-2">
          <div className="bg-gradient-to-tr from-indigo-500 to-accent-600 p-2 rounded-xl shadow-lg shadow-indigo-500/20">
            <Layers className="w-6 h-6 text-[#0a0f1d]" />
          </div>
          <span className="text-xl font-bold tracking-tight bg-gradient-to-r from-white to-slate-300 bg-clip-text text-transparent font-display">
            CorVault
          </span>
        </div>

        <div className="hidden md:flex items-center gap-8 text-sm font-medium text-slate-400">
          <a href="#features" className="hover:text-accent-500 transition-colors">Features</a>
          <a href="#tech" className="hover:text-accent-500 transition-colors">Architecture</a>
          <a href="#roles" className="hover:text-accent-500 transition-colors">Interbank Roles</a>
        </div>

        <div>
          {isAuthenticated ? (
            <Link
              to="/dashboard"
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-accent-500 text-[#0a0f1d] font-semibold text-sm hover:bg-accent-600 transition-all duration-300 hover:scale-[1.02]"
            >
              Go to Dashboard <ArrowRight className="w-4 h-4" />
            </Link>
          ) : (
            <a
              href="#portal"
              className="inline-flex items-center gap-2 px-5 py-2.5 rounded-full bg-slate-800 text-slate-200 border border-slate-700/60 font-semibold text-sm hover:bg-slate-700 hover:border-slate-600 transition-all duration-300"
            >
              Access Portal
            </a>
          )}
        </div>
      </header>

      {/* Main Container */}
      <main className="relative z-10 max-w-7xl mx-auto px-6 pt-10 md:pt-16 pb-24">
        {/* HERO Split Section */}
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center min-h-[75vh]">
          {/* Hero Left Content */}
          <div className="lg:col-span-6 flex flex-col space-y-6">
            <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-indigo-500/10 border border-indigo-500/30 text-indigo-300 text-xs font-semibold w-fit">
              <Cpu className="w-3.5 h-3.5 animate-pulse" />
              <span>Corda Distributed Ledger Technology (DLT)</span>
            </div>
            
            <h1 className="text-4xl md:text-5xl lg:text-6xl font-black tracking-tight leading-tight text-white font-display">
              The Sovereign <br />
              <span className="bg-gradient-to-r from-accent-500 via-brand-400 to-indigo-400 bg-clip-text text-transparent">
                Trade Settlement
              </span> <br />
              Ecosystem
            </h1>

            <p className="text-slate-400 text-base md:text-lg max-w-xl leading-relaxed">
              Accelerate global trade settlement, secure physical invoice financing, and verify logistics flows with the ultimate enterprise-grade ledger system powered by Corda and MongoDB Atlas.
            </p>

            {/* Quick Metrics */}
            <div className="grid grid-cols-3 gap-6 pt-6 border-t border-slate-800/60">
              <div>
                <p className="text-3xl font-extrabold text-white">0s</p>
                <p className="text-xs text-slate-500 uppercase font-semibold mt-1">Settlement Lag</p>
              </div>
              <div>
                <p className="text-3xl font-extrabold text-accent-500">100%</p>
                <p className="text-xs text-slate-500 uppercase font-semibold mt-1">Audited Ledger</p>
              </div>
              <div>
                <p className="text-3xl font-extrabold text-white">Corda</p>
                <p className="text-xs text-slate-500 uppercase font-semibold mt-1">Notary Network</p>
              </div>
            </div>

            {/* Micro Corda visual nodes simulator */}
            <div className="hidden sm:flex items-center gap-4 p-4 rounded-xl bg-slate-900/60 border border-slate-800/80 max-w-md shadow-inner mt-4">
              <div className="flex -space-x-2">
                <span className="w-8 h-8 rounded-full bg-blue-500/20 border border-blue-400 flex items-center justify-center text-xs font-bold text-blue-300">IMP</span>
                <span className="w-8 h-8 rounded-full bg-emerald-500/20 border border-emerald-400 flex items-center justify-center text-xs font-bold text-emerald-300">EXP</span>
                <span className="w-8 h-8 rounded-full bg-purple-500/20 border border-purple-400 flex items-center justify-center text-xs font-bold text-purple-300">BNK</span>
              </div>
              <div className="flex-1">
                <p className="text-xs font-bold text-slate-300">Corda Peer-to-Peer Network</p>
                <p className="text-[10px] text-slate-500">Node Status: <span className="text-emerald-400 font-semibold">Active & Synced</span></p>
              </div>
              <div className="flex items-center gap-1">
                <span className="w-2 h-2 rounded-full bg-emerald-400 animate-ping" />
                <span className="w-1.5 h-1.5 rounded-full bg-emerald-400" />
              </div>
            </div>
          </div>

          {/* Hero Right: Unified Portal (Sign-in & Sign-up) */}
          <div id="portal" className="lg:col-span-6 lg:pl-6">
            <div className="bg-slate-900/80 border border-slate-800/80 rounded-2xl p-6 sm:p-8 shadow-2xl backdrop-blur-md relative overflow-hidden">
              {/* Header inside Card */}
              <div className="flex items-center justify-between mb-8 border-b border-slate-800/60 pb-4">
                <div className="flex gap-4">
                  <button
                    onClick={() => {
                      setActiveTab('login')
                      setError('')
                      setSuccess('')
                    }}
                    className={`pb-3 text-lg font-bold transition-all relative ${
                      activeTab === 'login' ? 'text-white' : 'text-slate-500 hover:text-slate-300'
                    }`}
                  >
                    Portal Login
                    {activeTab === 'login' && (
                      <motion.div
                        layoutId="activeTabUnderline"
                        className="absolute bottom-[-1px] left-0 right-0 h-0.5 bg-accent-500"
                      />
                    )}
                  </button>
                  <button
                    onClick={() => {
                      setActiveTab('register')
                      setError('')
                      setSuccess('')
                    }}
                    className={`pb-3 text-lg font-bold transition-all relative ${
                      activeTab === 'register' ? 'text-white' : 'text-slate-500 hover:text-slate-300'
                    }`}
                  >
                    Register Member
                    {activeTab === 'register' && (
                      <motion.div
                        layoutId="activeTabUnderline"
                        className="absolute bottom-[-1px] left-0 right-0 h-0.5 bg-accent-500"
                      />
                    )}
                  </button>
                </div>
                <div className="hidden sm:flex items-center gap-1.5 text-xs text-slate-500 font-semibold bg-[#0a0f1d] px-2.5 py-1 rounded-md border border-slate-800">
                  <Server className="w-3.5 h-3.5 text-slate-400" />
                  <span>Atlas Synced</span>
                </div>
              </div>

              {/* Session active alert overlay */}
              {isAuthenticated ? (
                <div className="py-8 text-center space-y-6">
                  <div className="w-16 h-16 rounded-full bg-accent-500/10 border border-accent-500/30 flex items-center justify-center mx-auto text-accent-500 shadow-lg shadow-accent-500/5">
                    <CheckCircle2 className="w-8 h-8" />
                  </div>
                  <div>
                    <h3 className="text-xl font-bold text-white mb-2">Active Session Verified</h3>
                    <p className="text-slate-400 text-sm max-w-sm mx-auto">
                      You are signed in as a verified member. Navigate to the core CorVault settlement workspace below.
                    </p>
                  </div>
                  <Button
                    variant="primary"
                    size="lg"
                    className="w-full font-bold shadow-lg shadow-accent-500/20"
                    onClick={() => navigate('/dashboard')}
                  >
                    Enter Workspace <ArrowRight className="w-5 h-5 ml-1 inline" />
                  </Button>
                </div>
              ) : (
                <form onSubmit={handleSubmit} className="space-y-5">
                  {error && (
                    <Alert variant="danger" title="Request Failed" onClose={() => setError('')}>
                      {error}
                    </Alert>
                  )}
                  {success && (
                    <Alert variant="success" title="Success" onClose={() => setSuccess('')}>
                      {success}
                    </Alert>
                  )}

                  {/* Register Name */}
                  {activeTab === 'register' && (
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">
                          Full Name
                        </label>
                        <Input
                          placeholder="Elizabeth Windsor"
                          value={fullName}
                          onChange={(e) => setFullName(e.target.value)}
                          className="bg-[#0f172a] border-slate-800 text-slate-100 placeholder-slate-600 focus:border-accent-500 focus:ring-accent-500"
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">
                          Institution (Bank/Company)
                        </label>
                        <Input
                          placeholder="Barclays Bank PLC"
                          value={institution}
                          onChange={(e) => setInstitution(e.target.value)}
                          className="bg-[#0f172a] border-slate-800 text-slate-100 placeholder-slate-600 focus:border-accent-500 focus:ring-accent-500"
                        />
                      </div>
                    </div>
                  )}

                  {/* Email & Password */}
                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">
                        Member Email
                      </label>
                      <div className="relative">
                        <Mail className="absolute left-3.5 top-3.5 w-4 h-4 text-slate-500" />
                        <Input
                          type="email"
                          placeholder="john@hsbc.com"
                          value={email}
                          onChange={(e) => setEmail(e.target.value)}
                          className="pl-11 bg-[#0f172a] border-slate-800 text-slate-100 placeholder-slate-600 focus:border-accent-500 focus:ring-accent-500"
                        />
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">
                        Security Token Password
                      </label>
                      <div className="relative">
                        <Lock className="absolute left-3.5 top-3.5 w-4 h-4 text-slate-500" />
                        <Input
                          type={showPassword ? 'text' : 'password'}
                          placeholder="••••••••"
                          value={password}
                          onChange={(e) => setPassword(e.target.value)}
                          className="pl-11 pr-11 bg-[#0f172a] border-slate-800 text-slate-100 placeholder-slate-600 focus:border-accent-500 focus:ring-accent-500"
                        />
                        <button
                          type="button"
                          onClick={() => setShowPassword(!showPassword)}
                          className="absolute right-3.5 top-3.5 text-slate-500 hover:text-slate-300"
                        >
                          {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                        </button>
                      </div>
                    </div>
                  </div>

                  {/* Role Selector Card */}
                  <div>
                    <label className="block text-xs font-semibold text-slate-400 uppercase tracking-wider mb-2">
                      Assign Network Role
                    </label>
                    <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
                      {rolesConfig.map((r) => {
                        const Icon = r.icon
                        const isSelected = selectedRole === r.id
                        return (
                          <button
                            key={r.id}
                            type="button"
                            onClick={() => {
                              setSelectedRole(r.id)
                              setHoveredRole(r.id)
                            }}
                            className={`flex flex-col items-center p-2.5 rounded-xl border text-center transition-all ${
                              isSelected
                                ? 'bg-indigo-500/10 border-accent-500/80 text-white shadow-md'
                                : 'bg-[#0f172a]/80 border-slate-800/80 text-slate-400 hover:bg-[#0f172a] hover:text-slate-300'
                            }`}
                          >
                            <Icon className={`w-4 h-4 mb-1.5 ${isSelected ? 'text-accent-500' : 'text-slate-500'}`} />
                            <span className="text-[10px] font-semibold truncate w-full">{r.label}</span>
                          </button>
                        )
                      })}
                    </div>
                  </div>

                  {/* Submission */}
                  <Button
                    variant="primary"
                    size="lg"
                    isLoading={loading}
                    type="submit"
                    className="w-full font-bold shadow-lg shadow-accent-500/10 mt-2"
                  >
                    {activeTab === 'login' ? 'Confirm Credentials & Connect' : 'Initialize Node Member'}
                  </Button>

                  {/* Footer Terms */}
                  <p className="text-[10px] text-slate-500 text-center mt-2 leading-relaxed">
                    By accessing this Corda node gateway, you consent to cryptographically sign all state transition operations according to interbank settlement regulations.
                  </p>
                </form>
              )}
            </div>
          </div>
        </div>

        {/* INTERACTIVE ROLES GUIDE SECTION */}
        <section id="roles" className="pt-24 pb-16">
          <div className="text-center max-w-3xl mx-auto mb-16">
            <h2 className="text-3xl font-extrabold text-white mb-4 font-display">Interbank Node Roles Guide</h2>
            <p className="text-slate-400 text-sm">
              CorVault uses distinct cryptography templates for each user role, restricting access to authorized workflows. Tap on a role card to instantly auto-populate connection test credentials!
            </p>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
            {rolesConfig.map((r) => {
              const Icon = r.icon
              const isSelected = hoveredRole === r.id
              return (
                <div
                  key={r.id}
                  onClick={() => handleDemoQuickFill(r)}
                  className={`p-6 rounded-2xl border cursor-pointer transition-all duration-300 flex flex-col justify-between ${
                    isSelected
                      ? 'bg-slate-900 border-accent-500 shadow-xl shadow-accent-500/5 translate-y-[-4px]'
                      : 'bg-slate-900/40 border-slate-800 hover:bg-slate-900/60 hover:border-slate-700/60'
                  }`}
                >
                  <div>
                    <div className="flex items-center justify-between mb-4">
                      <div className={`p-2.5 rounded-xl bg-gradient-to-tr ${r.color} text-[#0a0f1d]`}>
                        <Icon className="w-5 h-5" />
                      </div>
                      <div className="w-1.5 h-1.5 rounded-full bg-emerald-400" />
                    </div>

                    <h3 className="text-base font-bold text-white mb-2">{r.label}</h3>
                    <p className="text-xs text-slate-400 leading-relaxed mb-4">{r.description}</p>
                  </div>

                  <div>
                    <div className="space-y-1.5 border-t border-slate-800/80 pt-4">
                      <p className="text-[10px] uppercase font-bold text-slate-500 tracking-wider">Authorized Flows</p>
                      {r.capabilities.map((c, i) => (
                        <div key={i} className="flex items-center gap-1.5 text-[11px] text-slate-300">
                          <CheckCircle2 className="w-3.5 h-3.5 text-accent-500 flex-shrink-0" />
                          <span>{c}</span>
                        </div>
                      ))}
                    </div>

                    <button
                      type="button"
                      className="mt-6 w-full flex items-center justify-center gap-1.5 py-2 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs text-slate-200 border border-slate-700 font-semibold"
                    >
                      Connect Demo Node
                    </button>
                  </div>
                </div>
              )
            })}
          </div>
        </section>

        {/* CORE PLATFORM FEATURES */}
        <section id="features" className="pt-24 border-t border-slate-800/40">
          <div className="grid grid-cols-1 lg:grid-cols-12 gap-12 items-center">
            <div className="lg:col-span-5 flex flex-col space-y-6">
              <h2 className="text-3xl font-extrabold text-white leading-tight font-display">
                Enterprise Blockchain <br />
                Tailored for Global Finance
              </h2>
              <p className="text-slate-400 text-sm leading-relaxed">
                By integrating a real-time Corda Distributed Ledger (DLT) notary network with high-performance MongoDB Atlas backend storage, CorVault eliminates payment risk, fraud vectors, and transaction latency.
              </p>

              <div className="space-y-4">
                {[
                  {
                    title: 'Bilateral State Consistency',
                    desc: 'Corda ensures trade agreement terms are shared strictly between parties, ensuring complete privacy.'
                  },
                  {
                    title: 'Automated Real-Time Settlements',
                    desc: 'Payments transfer immediately upon shipment confirmation, verified via independent carrier API integrations.'
                  },
                  {
                    title: 'Enterprise MongoDB Storage',
                    desc: 'Ensures transaction details, system audit logs, and status records are retrieved instantly with high throughput.'
                  }
                ].map((item, idx) => (
                  <div key={idx} className="flex gap-4">
                    <div className="w-8 h-8 rounded-full bg-accent-500/10 border border-accent-500/30 flex items-center justify-center text-accent-500 font-bold flex-shrink-0 text-sm">
                      {idx + 1}
                    </div>
                    <div>
                      <h4 className="font-bold text-white text-sm">{item.title}</h4>
                      <p className="text-xs text-slate-400 mt-1">{item.desc}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="lg:col-span-7">
              {/* Stunning tech visual card representation */}
              <div className="p-8 rounded-2xl bg-gradient-to-br from-slate-900 to-indigo-950/20 border border-slate-800 shadow-2xl relative overflow-hidden">
                <div className="absolute top-0 right-0 w-40 h-40 bg-accent-500/5 rounded-full blur-[80px]" />
                
                <h3 className="text-xl font-bold text-white mb-6 flex items-center gap-2 font-display">
                  <Activity className="w-5 h-5 text-accent-500" />
                  CorVault Transaction Lifecycle Engine
                </h3>

                <div className="space-y-6">
                  {/* Step 1 */}
                  <div className="flex items-center justify-between p-3.5 rounded-xl bg-slate-950/50 border border-slate-800/80">
                    <div className="flex items-center gap-3">
                      <div className="w-2.5 h-2.5 rounded-full bg-yellow-400 animate-ping" />
                      <div>
                        <p className="text-xs font-bold text-slate-300">1. Draft & Review Contract</p>
                        <p className="text-[10px] text-slate-500">Importer and Exporter agree on terms</p>
                      </div>
                    </div>
                    <span className="text-[10px] font-mono text-slate-400">PENDING_APPROVAL</span>
                  </div>

                  {/* Step 2 */}
                  <div className="flex items-center justify-between p-3.5 rounded-xl bg-slate-950/50 border border-slate-800/80">
                    <div className="flex items-center gap-3">
                      <div className="w-2.5 h-2.5 rounded-full bg-blue-500" />
                      <div>
                        <p className="text-xs font-bold text-slate-300">2. Issue Letter of Credit</p>
                        <p className="text-[10px] text-slate-500">Issuing Bank lock collateral state</p>
                      </div>
                    </div>
                    <span className="text-[10px] font-mono text-blue-400">BANK_APPROVED</span>
                  </div>

                  {/* Step 3 */}
                  <div className="flex items-center justify-between p-3.5 rounded-xl bg-[#0a0f1d] border border-slate-800/20 opacity-70">
                    <div className="flex items-center gap-3">
                      <div className="w-2.5 h-2.5 rounded-full bg-slate-650" />
                      <div>
                        <p className="text-xs font-bold text-slate-500">3. Cargo Transit Verification</p>
                        <p className="text-[10px] text-slate-650">Carrier uploads tracking manifest state</p>
                      </div>
                    </div>
                    <span className="text-[10px] font-mono text-slate-500">IN_TRANSIT</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* TECHNICAL STACK SECTION */}
        <section id="tech" className="pt-24 pb-8">
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            {[
              { title: 'Corda DLT', desc: 'Secure notary ledger network', icon: Layers },
              { title: 'Spring Boot 3', desc: 'Enterprise integration gateway', icon: Server },
              { title: 'MongoDB Atlas', desc: 'Document store database', icon: Cpu },
              { title: 'React 18', desc: 'Premium responsive portal', icon: Globe }
            ].map((techItem, idx) => {
              const TechIcon = techItem.icon
              return (
                <div key={idx} className="p-6 rounded-2xl bg-slate-900/40 border border-slate-800/80 text-center">
                  <div className="w-10 h-10 rounded-xl bg-slate-800 flex items-center justify-center mx-auto mb-4 text-accent-500 border border-slate-700/60">
                    <TechIcon className="w-5 h-5" />
                  </div>
                  <h4 className="font-bold text-white text-sm">{techItem.title}</h4>
                  <p className="text-xs text-slate-500 mt-1">{techItem.desc}</p>
                </div>
              )
            })}
          </div>
        </section>
      </main>

      {/* Footer */}
      <footer className="bg-[#080d19] border-t border-slate-800/60 py-8 relative z-10">
        <div className="max-w-7xl mx-auto px-6 flex flex-col md:flex-row items-center justify-between text-xs text-slate-500 gap-4">
          <div className="flex items-center gap-2">
            <Layers className="w-4 h-4 text-accent-500" />
            <span className="font-semibold text-slate-400">CorVault Settlements Ltd.</span>
          </div>
          <p>© 2026 CorVault. Sovereign DLT Interbank Settlement Architecture. All rights reserved.</p>
        </div>
      </footer>
    </div>
  )
}

export default Landing
