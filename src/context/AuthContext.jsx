import React, { createContext, useContext, useState, useEffect } from 'react'
import { authService, tokenStore } from '../services/api'

const AuthContext = createContext()

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [isAuthenticated, setIsAuthenticated] = useState(false)

  // Load user from localStorage on mount
  useEffect(() => {
    const storedUser = tokenStore.getUser()
    if (storedUser) {
      try {
        setUser(storedUser)
        setIsAuthenticated(true)
      } catch (e) {
        tokenStore.clearSession()
      }
    }
    setLoading(false)
  }, [])

  const mapRoleToBackend = (role) => {
    if (!role) return null
    const mapping = {
      'Importer': 'IMPORTER',
      'Exporter': 'EXPORTER',
      'Bank Officer': 'BANK_OFFICER',
      'Shipping Agency': 'SHIPPING_AGENCY',
      'Admin': 'ADMIN'
    }
    return mapping[role] || role.toUpperCase().replace(' ', '_')
  }

  const login = async (email, password, role) => {
    const backendRole = mapRoleToBackend(role)
    const response = await authService.login({ email, password, role: backendRole })
    const { accessToken, refreshToken, user } = response.data
    tokenStore.setSession({ accessToken, refreshToken, user })
    setUser(user)
    setIsAuthenticated(true)
    return user
  }

  const register = async (email, password, role, institution, fullName) => {
    const backendRole = mapRoleToBackend(role)
    const response = await authService.register({
      email,
      password,
      role: backendRole,
      fullName: fullName || email.split('@')[0],
      institution,
    })
    const { accessToken, refreshToken, user } = response.data
    tokenStore.setSession({ accessToken, refreshToken, user })
    setUser(user)
    setIsAuthenticated(true)
    return user
  }

  const logout = () => {
    setUser(null)
    setIsAuthenticated(false)
    tokenStore.clearSession()
  }

  const updateUserProfile = (updates) => {
    const updatedUser = { ...user, ...updates }
    setUser(updatedUser)
    tokenStore.setSession({ user: updatedUser })
  }

  return (
    <AuthContext.Provider
      value={{
        user,
        loading,
        isAuthenticated,
        login,
        register,
        logout,
        updateUserProfile,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return context
}
