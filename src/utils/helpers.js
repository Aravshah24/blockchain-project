import { format, formatDistance, parseISO } from 'date-fns'

/**
 * Format date to readable format
 */
export const formatDate = (date) => {
  try {
    const parsed = typeof date === 'string' ? parseISO(date) : new Date(date)
    return format(parsed, 'MMM dd, yyyy')
  } catch {
    return 'Invalid date'
  }
}

/**
 * Format date and time
 */
export const formatDateTime = (date) => {
  try {
    const parsed = typeof date === 'string' ? parseISO(date) : new Date(date)
    return format(parsed, 'MMM dd, yyyy HH:mm')
  } catch {
    return 'Invalid date'
  }
}

/**
 * Format relative time (e.g., "2 hours ago")
 */
export const formatRelativeTime = (date) => {
  try {
    const parsed = typeof date === 'string' ? parseISO(date) : new Date(date)
    return formatDistance(parsed, new Date(), { addSuffix: true })
  } catch {
    return 'Invalid date'
  }
}

/**
 * Format currency
 */
export const formatCurrency = (amount, currency = 'USD') => {
  const formatter = new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
  })
  return formatter.format(amount)
}

/**
 * Parse currency string to number
 */
export const parseCurrency = (value) => {
  const cleaned = value.replace(/[^0-9.-]+/g, '')
  return parseFloat(cleaned) || 0
}

/**
 * Format percentage
 */
export const formatPercent = (value, decimals = 1) => {
  return `${(value).toFixed(decimals)}%`
}

/**
 * Format large numbers with abbreviations
 */
export const formatNumber = (value) => {
  if (value >= 1000000) {
    return `${(value / 1000000).toFixed(1)}M`
  }
  if (value >= 1000) {
    return `${(value / 1000).toFixed(1)}K`
  }
  return value.toString()
}

/**
 * Format wallet/contract address (truncate)
 */
export const formatAddress = (address) => {
  if (!address || address.length < 10) return address
  return `${address.substring(0, 6)}...${address.substring(address.length - 4)}`
}

/**
 * Format transaction hash (truncate)
 */
export const formatHash = (hash) => {
  if (!hash || hash.length < 10) return hash
  return `${hash.substring(0, 8)}...${hash.substring(hash.length - 6)}`
}

/**
 * Get status badge styling
 */
export const getStatusStyle = (status) => {
  const styles = {
    'Active': 'bg-success-500/10 text-success-400',
    'Completed': 'bg-success-500/10 text-success-400',
    'Verified': 'bg-success-500/10 text-success-400',
    'Pending Approval': 'bg-warning-500/10 text-warning-400',
    'Processing': 'bg-warning-500/10 text-warning-400',
    'Pending': 'bg-warning-500/10 text-warning-400',
    'Pending Validation': 'bg-warning-500/10 text-warning-400',
    'Rejected': 'bg-danger-500/10 text-danger-400',
    'Failed': 'bg-danger-500/10 text-danger-400',
    'Inactive': 'bg-slate-500/10 text-slate-400',
    'In Transit': 'bg-brand-500/10 text-brand-400',
    'Port Processing': 'bg-brand-500/10 text-brand-400',
    'Committed': 'bg-success-500/10 text-success-400',
    'Under Investigation': 'bg-warning-500/10 text-warning-400',
    'Flagged': 'bg-danger-500/10 text-danger-400',
    'Resolved': 'bg-success-500/10 text-success-400',
  }
  return styles[status] || 'bg-slate-500/10 text-slate-400'
}

/**
 * Validate email
 */
export const isValidEmail = (email) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  return emailRegex.test(email)
}

/**
 * Validate password strength
 */
export const getPasswordStrength = (password) => {
  let strength = 0
  if (password.length >= 8) strength++
  if (/[A-Z]/.test(password)) strength++
  if (/[0-9]/.test(password)) strength++
  if (/[^A-Za-z0-9]/.test(password)) strength++

  const levels = ['Weak', 'Fair', 'Good', 'Strong', 'Very Strong']
  return levels[strength] || 'Weak'
}

/**
 * Generate random ID
 */
export const generateId = (prefix = '') => {
  const timestamp = Date.now().toString(36)
  const randomStr = Math.random().toString(36).substring(2, 8)
  return prefix ? `${prefix}-${timestamp}${randomStr}` : `${timestamp}${randomStr}`
}

/**
 * Deep clone object
 */
export const deepClone = (obj) => {
  return JSON.parse(JSON.stringify(obj))
}

/**
 * Merge objects
 */
export const mergeObjects = (...objects) => {
  return objects.reduce((acc, obj) => ({ ...acc, ...obj }), {})
}

/**
 * Filter object by keys
 */
export const filterObject = (obj, keys) => {
  return keys.reduce((acc, key) => {
    if (key in obj) acc[key] = obj[key]
    return acc
  }, {})
}

/**
 * Get random item from array
 */
export const getRandomItem = (array) => {
  return array[Math.floor(Math.random() * array.length)]
}

/**
 * Chunk array
 */
export const chunkArray = (array, size) => {
  const chunks = []
  for (let i = 0; i < array.length; i += size) {
    chunks.push(array.slice(i, i + size))
  }
  return chunks
}

/**
 * Group array by key
 */
export const groupByKey = (array, key) => {
  return array.reduce((result, item) => {
    const group = item[key]
    if (!result[group]) result[group] = []
    result[group].push(item)
    return result
  }, {})
}
