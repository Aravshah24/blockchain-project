import React, { useState, useEffect } from 'react'
import { Shield, User, Building, Heart, Check, RefreshCw } from 'lucide-react'
import { LayoutWithSidebar } from '../components/Layout'
import { Card, Button, Input, StatusBadge, ProgressBar } from '../components/UI'
import { profileService } from '../services/api'

const Settings = () => {
  const [profile, setProfile] = useState(null)
  const [loading, setLoading] = useState(true)
  const [updating, setUpdating] = useState(false)
  const [fullName, setFullName] = useState('')

  const fetchProfile = async () => {
    try {
      setLoading(true)
      const res = await profileService.getProfile()
      setProfile(res.data)
      setFullName(res.data.fullName || '')
    } catch (error) {
      console.error('Error fetching profile:', error)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchProfile()
  }, [])

  const handleUpdateProfile = async (e) => {
    e.preventDefault()
    setUpdating(true)
    try {
      await profileService.updateProfile({ fullName })
      alert('Profile updated successfully!')
      fetchProfile()
    } catch (error) {
      console.error('Error updating profile:', error)
      alert('Failed to update profile')
    } finally {
      setUpdating(false)
    }
  }

  if (loading) {
    return (
      <LayoutWithSidebar>
        <div className="p-8 text-center text-slate-500">Loading settings...</div>
      </LayoutWithSidebar>
    )
  }

  if (!profile) {
    return (
      <LayoutWithSidebar>
        <div className="p-8 text-center text-danger-500">Failed to load user profile.</div>
      </LayoutWithSidebar>
    )
  }

  const isImporter = profile.role === 'IMPORTER'
  const creditLimit = profile.creditLimit || 0
  const creditUsed = profile.creditUsed || 0
  const creditAvailable = creditLimit - creditUsed
  const limitUsagePercent = creditLimit > 0 ? (creditUsed / creditLimit) * 100 : 0

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6 max-w-4xl mx-auto">
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">Settings & Profile</h1>
          <p className="text-slate-500">Manage your institutional identity, security parameters, and risk preferences.</p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Sidebar overview */}
          <div className="md:col-span-1 space-y-6">
            <Card className="p-6 text-center space-y-4">
              <div className="relative inline-block">
                <img
                  src={profile.avatarUrl || `https://api.dicebear.com/7.x/avataaars/svg?seed=${profile.email}`}
                  alt="Avatar"
                  className="w-24 h-24 rounded-full mx-auto border-2 border-brand-500 bg-slate-50"
                />
              </div>
              <div>
                <h2 className="font-bold text-lg text-slate-950">{profile.fullName}</h2>
                <p className="text-sm text-slate-400 font-mono">{profile.email}</p>
                <Badge variant="primary" className="mt-2">{profile.role}</Badge>
              </div>
            </Card>

            <Card className="p-6 space-y-3">
              <h3 className="font-semibold text-slate-900 text-sm border-b pb-1">Corda Node Connection</h3>
              <div className="text-xs space-y-2">
                <div>
                  <span className="text-slate-400 block">Assigned Node Name</span>
                  <span className="font-mono font-medium text-slate-800 break-all">{profile.nodeName}</span>
                </div>
                <div>
                  <span className="text-slate-400 block">Connection Status</span>
                  <span className="text-success-600 font-semibold">{profile.nodeStatus || 'Connected'}</span>
                </div>
              </div>
            </Card>
          </div>

          {/* Main settings tabs */}
          <div className="md:col-span-2 space-y-6">
            {/* Risk & Credit Profile (Importers only) */}
            {isImporter && (
              <Card className="p-6 space-y-4 border-l-4 border-brand-500">
                <h3 className="font-semibold text-slate-900 flex items-center gap-2">
                  <Shield className="w-5 h-5 text-brand-600" /> Importer Risk & Credit Profile
                </h3>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div className="bg-slate-50 p-3 rounded-lg border border-slate-100">
                    <span className="text-slate-400 block">KYC Status</span>
                    <span className={`font-semibold ${profile.kycStatus === 'VERIFIED' ? 'text-success-600' : 'text-danger-600'}`}>
                      {profile.kycStatus || 'PENDING'}
                    </span>
                  </div>
                  <div className="bg-slate-50 p-3 rounded-lg border border-slate-100">
                    <span className="text-slate-400 block">Interbank Risk Score</span>
                    <span className="font-bold text-slate-900">{profile.riskScore || 0} / 100</span>
                  </div>
                </div>

                <div className="space-y-2">
                  <div className="flex justify-between text-xs">
                    <span className="text-slate-400">Credit Limit Usage (${creditUsed} / ${creditLimit})</span>
                    <span className="font-semibold text-slate-700">{limitUsagePercent.toFixed(1)}%</span>
                  </div>
                  <ProgressBar value={limitUsagePercent} max={100} />
                  <p className="text-xs text-slate-400">Available Financing Reserve: ${creditAvailable.toLocaleString()}</p>
                </div>
              </Card>
            )}

            {/* Edit details */}
            <Card className="p-6">
              <h3 className="font-semibold text-slate-900 mb-4 flex items-center gap-2">
                <User className="w-5 h-5 text-brand-600" /> Profile Information
              </h3>
              <form onSubmit={handleUpdateProfile} className="space-y-4">
                <Input
                  label="Full Name"
                  placeholder="Enter full name"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                />
                <Input
                  label="Email (Read Only)"
                  type="email"
                  value={profile.email}
                  disabled
                />
                <Input
                  label="Institution"
                  value={profile.institutionId || (profile.institution ? profile.institution.name : 'None')}
                  disabled
                />
                <Button type="submit" variant="primary" isLoading={updating}>
                  Save Profile
                </Button>
              </form>
            </Card>
          </div>
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default Settings
