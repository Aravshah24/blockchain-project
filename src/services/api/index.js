import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
const ACCESS_TOKEN_KEY = 'accessToken'
const REFRESH_TOKEN_KEY = 'refreshToken'
const USER_KEY = 'user'

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
})

const authClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
})

const getStoredAccessToken = () => localStorage.getItem(ACCESS_TOKEN_KEY)
const getStoredRefreshToken = () => localStorage.getItem(REFRESH_TOKEN_KEY)

export const tokenStore = {
  setSession({ accessToken, refreshToken, user }) {
    if (accessToken) localStorage.setItem(ACCESS_TOKEN_KEY, accessToken)
    if (refreshToken) localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken)
    if (user) localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  clearSession() {
    localStorage.removeItem(ACCESS_TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  },
  getUser() {
    const user = localStorage.getItem(USER_KEY)
    return user ? JSON.parse(user) : null
  },
}

apiClient.interceptors.request.use((config) => {
  const token = getStoredAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

authClient.interceptors.request.use((config) => {
  const token = getStoredAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let isRefreshing = false
let refreshQueue = []

const flushRefreshQueue = (error, token = null) => {
  refreshQueue.forEach((promise) => {
    if (error) {
      promise.reject(error)
    } else {
      promise.resolve(token)
    }
  })
  refreshQueue = []
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          refreshQueue.push({ resolve, reject })
        }).then((token) => {
          originalRequest.headers.Authorization = `Bearer ${token}`
          return apiClient(originalRequest)
        })
      }

      originalRequest._retry = true
      isRefreshing = true
      try {
        const refreshToken = getStoredRefreshToken()
        if (!refreshToken) {
          throw error
        }
        const refreshResponse = await authClient.post('/auth/refresh', {
          refreshToken,
        })
        const { accessToken, refreshToken: newRefreshToken, user } = refreshResponse.data.data
        tokenStore.setSession({ accessToken, refreshToken: newRefreshToken, user })
        flushRefreshQueue(null, accessToken)
        originalRequest.headers.Authorization = `Bearer ${accessToken}`
        return apiClient(originalRequest)
      } catch (refreshError) {
        tokenStore.clearSession()
        flushRefreshQueue(refreshError, null)
        return Promise.reject(refreshError)
      } finally {
        isRefreshing = false
      }
    }
    return Promise.reject(error)
  }
)

const unwrap = (response) => ({ data: response.data?.data ?? response.data })

export const authService = {
  login: async (payload) => unwrap(await authClient.post('/auth/login', payload)),
  register: async (payload) => unwrap(await authClient.post('/auth/register', payload)),
  refresh: async (payload) => unwrap(await authClient.post('/auth/refresh', payload)),
}

export const dashboardService = {
  getStats: async () => unwrap(await apiClient.get('/dashboard/stats')),
  getTransactionHistory: async (limit = 5) => unwrap(await apiClient.get('/dashboard/transactions', { params: { limit } })),
  getActivities: async (limit = 5) => unwrap(await apiClient.get('/dashboard/activities', { params: { limit } })),
  getChartData: async () => unwrap(await apiClient.get('/dashboard/charts')),
}

export const tradeService = {
  createTrade: async (tradeData) => unwrap(await apiClient.post('/trades/create', tradeData)),
  getTrades: async () => unwrap(await apiClient.get('/trades')),
  getTradeById: async (id) => unwrap(await apiClient.get(`/trades/${id}`)),
  updateTrade: async (id, updates) => unwrap(await apiClient.put(`/trades/${id}`, updates)),
  approveTrade: async (id) => unwrap(await apiClient.post(`/trades/${id}/exporter-approve`)),
  requestLoc: async (id) => unwrap(await apiClient.post(`/trades/${id}/request-loc`)),
  issueLoc: async (id) => unwrap(await apiClient.post(`/trades/${id}/bank-approve-loc`)),
  shipGoods: async (id, shipmentData) => unwrap(await apiClient.post(`/trades/${id}/ship-goods`, shipmentData)),
  confirmDelivery: async (id) => unwrap(await apiClient.post(`/trades/${id}/confirm-delivery`)),
  releaseSettlement: async (id) => unwrap(await apiClient.post(`/trades/${id}/release-settlement`)),
  completeTrade: async (id) => unwrap(await apiClient.post(`/trades/${id}/complete`)),
  rejectTrade: async (id, reason) => unwrap(await apiClient.post(`/trades/${id}/reject`, { reason })),
  getTimeline: async (id) => unwrap(await apiClient.get(`/trades/${id}/timeline`)),
}

export const locService = {
  createLOC: async (locData) => unwrap(await apiClient.post('/loc/create', locData)),
  getLOCs: async () => unwrap(await apiClient.get('/loc')),
  getLOCById: async (id) => unwrap(await apiClient.get(`/loc/${id}`)),
  approveLOC: async (id) => unwrap(await apiClient.post(`/loc/${id}/approve`)),
  verifyLOC: async (id) => unwrap(await apiClient.post(`/loc/${id}/approve`)),
}

export const invoiceService = {
  uploadInvoice: async (file, invoiceData) => {
    const formData = new FormData()
    if (file) formData.append('file', file)
    formData.append(
      'request',
      new Blob([
        JSON.stringify({
          invoiceNumber: invoiceData.invoiceNumber || '',
          exporterName: invoiceData.exporterName || '',
          requestedAmount: invoiceData.requestedAmount || invoiceData.amount || '',
          currency: invoiceData.currency || 'USD',
        }),
      ], { type: 'application/json' })
    )
    return unwrap(await apiClient.post('/invoice-financing', formData, { headers: { 'Content-Type': 'multipart/form-data' } }))
  },
  requestFinancing: async (invoiceId, amount) => unwrap(await apiClient.post('/invoice-financing/request', { invoiceNumber: invoiceId, amount })),
  verifyInvoice: async (invoiceId) => unwrap(await apiClient.post('/invoice-financing/verify', { invoiceNumber: invoiceId })),
}

export const shipmentService = {
  getShipments: async () => unwrap(await apiClient.get('/shipment')),
  getShipmentById: async (id) => unwrap(await apiClient.get(`/shipment/${id}`)),
  updateShipmentStatus: async (id, status) => unwrap(await apiClient.post('/shipment/update', { shipmentNumber: id, status })),
  verifyShipment: async (id) => unwrap(await apiClient.post('/shipment/update', { shipmentNumber: id, status: 'VERIFIED' })),
}

export const blockchainService = {
  getTransactions: async () => unwrap(await apiClient.get('/blockchain/transactions')),
  getTransactionById: async (id) => unwrap(await apiClient.get(`/blockchain/transaction/${id}`)),
  getTransactionDetails: async (hash) => unwrap(await apiClient.get(`/blockchain/transaction/${hash}`)),
  getFlows: async () => unwrap(await apiClient.get('/blockchain/flows')),
}

export const fraudService = {
  getAlerts: async () => unwrap(await apiClient.get('/fraud/alerts')),
  getAlertById: async (id) => unwrap(await apiClient.get(`/fraud/alerts/${id}`)),
  investigateAlert: async (alertId, notes) => unwrap(await apiClient.post(`/fraud/${alertId}/investigate`, { notes })),
  resolveAlert: async (alertId, resolution) => unwrap(await apiClient.post(`/fraud/${alertId}/resolve`, { resolution })),
  checkFraud: async (payload) => unwrap(await apiClient.post('/fraud/check', payload)),
}

export const settlementService = {
  getSettlements: async () => unwrap(await apiClient.get('/settlement')),
  getSettlementById: async (id) => unwrap(await apiClient.get(`/settlement/${id}`)),
  initiateSettlement: async (settlementData) => unwrap(await apiClient.post('/settlement', settlementData)),
  approveSettlement: async (id, bankName) => unwrap(await apiClient.post(`/settlement/${id}/approve`, { bankName })),
}

export const userService = {
  getUsers: async () => unwrap(await apiClient.get('/users')),
  getUserById: async (id) => unwrap(await apiClient.get(`/users/${id}`)),
  createUser: async (userData) => unwrap(await apiClient.post('/users', userData)),
  updateUser: async (id, updates) => unwrap(await apiClient.put(`/users/${id}`, updates)),
  deactivateUser: async (id) => unwrap(await apiClient.put(`/users/${id}`, { active: false })),
}

export const auditService = {
  getLogs: async () => unwrap(await apiClient.get('/audit/logs')),
  getLogById: async (id) => unwrap(await apiClient.get(`/audit/logs/${id}`)),
  exportLogs: async () => unwrap(await apiClient.get('/audit/logs/export')),
}

export const profileService = {
  getProfile: async () => unwrap(await apiClient.get('/users/me')),
  updateProfile: async (updates) => {
    const user = tokenStore.getUser()
    if (!user?.id) {
      throw new Error('No active user session')
    }
    return unwrap(await apiClient.put(`/users/${user.id}`, updates))
  },
  updateNotificationSettings: async (settings) => unwrap(await apiClient.post('/users/me/notification-settings', settings)),
  updateSecuritySettings: async (settings) => unwrap(await apiClient.post('/users/me/security-settings', settings)),
  verifyNodeConnection: async () => unwrap(await apiClient.get('/blockchain/flows')),
}

export default {
  authService,
  dashboardService,
  tradeService,
  locService,
  invoiceService,
  shipmentService,
  blockchainService,
  fraudService,
  settlementService,
  userService,
  auditService,
  profileService,
  tokenStore,
}
