import React, { useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import {
  Menu,
  X,
  LayoutDashboard,
  FileText,
  AlertCircle,
  DollarSign,
  Truck,
  Layers,
  Shield,
  Settings,
  Users,
  BookOpen,
  ChevronDown,
  LogOut,
  Bell,
  Search,
  Moon,
  Sun,
} from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { useToggle } from '../../hooks/useCustom'

const DefaultAvatar = ({ className = 'w-10 h-10', dark = true }) => (
  <div className={`${className} rounded-full overflow-hidden ${dark ? 'bg-slate-800 border-slate-700/80' : 'bg-slate-200 border-slate-300'} border flex items-center justify-center flex-shrink-0 shadow-inner`}>
    <svg
      className={`w-full h-full ${dark ? 'text-slate-500' : 'text-slate-400'}`}
      fill="currentColor"
      viewBox="0 0 24 24"
    >
      <path d="M24 20.993V24H0v-2.996A14.977 14.977 0 0112.004 15c4.904 0 9.26 2.354 11.996 5.993zM16.002 8.999a4 4 0 11-8 0 4 4 0 018 0z" />
    </svg>
  </div>
)

export const Sidebar = ({ isOpen, onClose }) => {
  const location = useLocation()
  const { user, logout } = useAuth()
  const [expandedMenu, setExpandedMenu] = useState(null)

  const menuItems = [
    {
      label: 'Dashboard',
      icon: LayoutDashboard,
      path: '/dashboard',
    },
    {
      label: 'Trade Finance',
      icon: FileText,
      submenu: [
        { label: 'All Contracts', path: '/trade/contracts' },
        { label: 'Create Contract', path: '/trade/create' },
      ],
    },
    {
      label: 'Letter of Credit',
      icon: AlertCircle,
      submenu: [
        { label: 'View LoCs', path: '/loc/list' },
        { label: 'Create LoC', path: '/loc/create' },
      ],
    },
    {
      label: 'Invoice Financing',
      icon: DollarSign,
      submenu: [
        { label: 'My Invoices', path: '/invoices/list' },
        { label: 'Upload Invoice', path: '/invoices/upload' },
      ],
    },
    {
      label: 'Shipment Tracking',
      icon: Truck,
      path: '/shipments',
    },
    {
      label: 'Blockchain Monitor',
      icon: Layers,
      path: '/blockchain',
    },
    {
      label: 'Fraud Detection',
      icon: Shield,
      path: '/fraud',
    },
    {
      label: 'Settlement',
      icon: DollarSign,
      path: '/settlement',
    },
    {
      label: 'Audit Logs',
      icon: BookOpen,
      path: '/audit',
    },
  ]

  const adminItems = [
    {
      label: 'Admin Panel',
      icon: Users,
      submenu: [
        { label: 'User Management', path: '/admin/users' },
        { label: 'Institutions', path: '/admin/institutions' },
      ],
    },
  ]

  const getReadableRole = (role) => {
    if (!role) return ''
    const mapping = {
      'IMPORTER': 'Importer',
      'EXPORTER': 'Exporter',
      'BANK_OFFICER': 'Bank Officer',
      'SHIPPING_AGENCY': 'Shipping Agency',
      'ADMIN': 'System Administrator'
    }
    return mapping[role] || role
  }

  const getFilteredMenuItems = () => {
    const role = user?.role
    if (!role) return []

    if (role === 'ADMIN') return menuItems

    return menuItems
      .map(item => {
        let copy = { ...item }
        if (copy.submenu) {
          copy.submenu = [...copy.submenu]
          if (role === 'EXPORTER' || role === 'BANK_OFFICER') {
            if (copy.label === 'Trade Finance') {
              copy.submenu = copy.submenu.filter(s => s.label === 'All Contracts')
            }
            if (copy.label === 'Letter of Credit') {
              copy.submenu = copy.submenu.filter(s => s.label === 'View LoCs')
            }
          }
          if (role === 'BANK_OFFICER' && copy.label === 'Invoice Financing') {
            copy.submenu = copy.submenu.filter(s => s.label === 'My Invoices')
          }
        }
        return copy
      })
      .filter(item => {
        if (item.label === 'Dashboard' || item.label === 'Blockchain Monitor') return true
        
        if (role === 'IMPORTER') {
          return ['Trade Finance', 'Letter of Credit', 'Shipment Tracking'].includes(item.label)
        }
        if (role === 'EXPORTER') {
          return ['Trade Finance', 'Letter of Credit', 'Invoice Financing', 'Shipment Tracking'].includes(item.label)
        }
        if (role === 'BANK_OFFICER') {
          return [
            'Trade Finance',
            'Letter of Credit',
            'Invoice Financing',
            'Fraud Detection',
            'Settlement',
            'Audit Logs'
          ].includes(item.label)
        }
        if (role === 'SHIPPING_AGENCY') {
          return ['Shipment Tracking'].includes(item.label)
        }
        return false
      })
  }

  const activeMenuItems = getFilteredMenuItems()
  const isActive = (path) => location.pathname === path

  const toggleMenu = (index) => {
    setExpandedMenu(expandedMenu === index ? null : index)
  }

  return (
    <>
      {/* Mobile Overlay */}
      {isOpen && (
        <div
          className="fixed inset-0 bg-black/50 z-40 lg:hidden"
          onClick={onClose}
        />
      )}

      {/* Sidebar */}
      <aside
        className={`fixed left-0 top-0 h-screen w-64 bg-slate-900 border-r border-slate-800 transition-transform duration-300 z-50 lg:relative lg:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {/* Logo Area */}
        <div className="flex items-center justify-between h-16 px-6 border-b border-slate-800">
          <Link to="/" className="flex items-center gap-2 font-bold text-xl text-white font-display">
            <Layers className="w-6 h-6 text-accent-500" />
            <span>CorVault</span>
          </Link>
          <button
            onClick={onClose}
            className="lg:hidden p-2 hover:bg-slate-800 rounded-lg text-slate-400"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* User Info */}
        <div className="px-6 py-4 border-b border-slate-800">
          <div className="flex items-center gap-3">
            <DefaultAvatar className="w-10 h-10" dark={true} />
            <div className="flex-1 min-w-0">
              <p className="text-sm font-semibold text-white truncate">
                {user?.name || 'User'}
              </p>
              <p className="text-xs text-slate-400 truncate">{getReadableRole(user?.role)}</p>
            </div>
          </div>
        </div>

        {/* Navigation */}
        <nav className="flex-1 overflow-y-auto px-4 py-6">
          <div className="space-y-2">
            {activeMenuItems.map((item, idx) => (
              <div key={idx}>
                {item.submenu ? (
                  <button
                    onClick={() => toggleMenu(idx)}
                    className={`w-full flex items-center justify-between px-4 py-2.5 rounded-lg transition-colors ${
                      expandedMenu === idx
                        ? 'bg-slate-800 text-accent-500'
                        : 'text-slate-300 hover:bg-slate-800/60'
                    }`}
                  >
                    <span className="flex items-center gap-3">
                      <item.icon className="w-5 h-5 text-slate-400" />
                      {item.label}
                    </span>
                    <ChevronDown
                      className={`w-4 h-4 transition-transform ${
                        expandedMenu === idx ? 'rotate-180' : ''
                      }`}
                    />
                  </button>
                ) : (
                  <Link
                    to={item.path}
                    onClick={() => onClose()}
                    className={`flex items-center gap-3 px-4 py-2.5 rounded-lg transition-colors ${
                      isActive(item.path)
                        ? 'bg-accent-500/10 text-accent-500 border border-accent-500/20'
                        : 'text-slate-300 hover:bg-slate-800/60'
                    }`}
                  >
                    <item.icon className="w-5 h-5 text-slate-400" />
                    {item.label}
                  </Link>
                )}

                {/* Submenu Items */}
                {item.submenu && expandedMenu === idx && (
                  <div className="ml-4 mt-2 space-y-1 border-l border-slate-800 pl-4">
                    {item.submenu.map((subitem, subIdx) => (
                      <Link
                        key={subIdx}
                        to={subitem.path}
                        onClick={() => onClose()}
                        className={`block px-4 py-2 rounded-lg transition-colors text-sm ${
                          isActive(subitem.path)
                            ? 'bg-accent-500/10 text-accent-500'
                            : 'text-slate-400 hover:text-slate-300 hover:bg-slate-800/30'
                        }`}
                      >
                        {subitem.label}
                      </Link>
                    ))}
                  </div>
                )}
              </div>
            ))}

            {/* Admin Section */}
            {user?.role === 'ADMIN' && (
              <>
                <div className="my-4 border-t border-slate-850 pt-4">
                  <p className="text-xs font-semibold text-slate-500 uppercase px-4 mb-2">
                    Admin Panel
                  </p>
                  {adminItems.map((item, idx) => (
                    <div key={idx}>
                      {item.submenu ? (
                        <button
                          onClick={() => toggleMenu(activeMenuItems.length + idx)}
                          className={`w-full flex items-center justify-between px-4 py-2.5 rounded-lg transition-colors ${
                            expandedMenu === activeMenuItems.length + idx
                              ? 'bg-slate-800 text-brand-400'
                              : 'text-slate-300 hover:bg-slate-800/60'
                          }`}
                        >
                          <span className="flex items-center gap-3">
                            <item.icon className="w-5 h-5 text-slate-400" />
                            {item.label}
                          </span>
                          <ChevronDown
                            className={`w-4 h-4 transition-transform ${
                              expandedMenu === activeMenuItems.length + idx ? 'rotate-180' : ''
                            }`}
                          />
                        </button>
                      ) : null}

                      {item.submenu && expandedMenu === activeMenuItems.length + idx && (
                        <div className="ml-4 mt-2 space-y-1 border-l border-slate-800 pl-4">
                          {item.submenu.map((subitem, subIdx) => (
                            <Link
                              key={subIdx}
                              to={subitem.path}
                              onClick={() => onClose()}
                              className={`block px-4 py-2 rounded-lg transition-colors text-sm ${
                                isActive(subitem.path)
                                  ? 'bg-accent-500/10 text-accent-500'
                                  : 'text-slate-400 hover:text-slate-300 hover:bg-slate-800/30'
                              }`}
                            >
                              {subitem.label}
                            </Link>
                          ))}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </>
            )}
          </div>
        </nav>

        {/* Footer */}
        <div className="p-4 border-t border-slate-800 space-y-2">
          <Link
            to="/settings"
            onClick={() => onClose()}
            className="flex items-center gap-3 px-4 py-2 rounded-lg text-slate-300 hover:bg-slate-800 transition-colors"
          >
            <Settings className="w-5 h-5" />
            <span>Settings</span>
          </Link>
          <button
            onClick={() => {
              logout()
              onClose()
            }}
            className="w-full flex items-center gap-3 px-4 py-2 rounded-lg text-danger-400 hover:bg-danger-500/10 transition-colors"
          >
            <LogOut className="w-5 h-5" />
            <span>Logout</span>
          </button>
        </div>
      </aside>
    </>
  )
}

export const TopNavBar = ({ onSidebarToggle }) => {
  const { user } = useAuth()
  const [isDarkMode, setIsDarkMode] = useToggle(true)
  const [showNotifications, setShowNotifications] = useToggle(false)
  const [showUserMenu, setShowUserMenu] = useToggle(false)

  const notifications = [
    {
      id: 1,
      title: 'Trade Contract Approved',
      description: 'TRA-2024-5421 has been approved',
      timestamp: '5 minutes ago',
      unread: true,
    },
    {
      id: 2,
      title: 'Fraud Alert',
      description: 'Suspicious activity detected on INV-2024-452',
      timestamp: '1 hour ago',
      unread: true,
    },
    {
      id: 3,
      title: 'Settlement Completed',
      description: 'Payment of $500K transferred successfully',
      timestamp: '2 hours ago',
      unread: false,
    },
  ]

  return (
    <header className="h-16 bg-white border-b border-slate-200 px-6 flex items-center justify-between sticky top-0 z-40">
      <div className="flex items-center gap-4 flex-1">
        <button
          onClick={onSidebarToggle}
          className="lg:hidden p-2 hover:bg-slate-100 rounded-lg text-slate-700"
        >
          <Menu className="w-6 h-6" />
        </button>

        {/* Search Bar */}
        <div className="hidden md:flex flex-1 max-w-md items-center gap-2 px-4 py-2 bg-slate-100 rounded-lg border border-slate-200">
          <Search className="w-4 h-4 text-slate-400" />
          <input
            type="text"
            placeholder="Search trades, invoices, transactions..."
            className="flex-1 bg-transparent text-slate-700 placeholder-slate-400 focus:outline-none text-sm"
          />
        </div>
      </div>

      <div className="flex items-center gap-4">
        {/* Dark Mode Toggle */}
        <button
          onClick={() => setIsDarkMode()}
          className="p-2 hover:bg-slate-100 rounded-lg text-slate-700 transition-colors"
        >
          {isDarkMode ? (
            <Sun className="w-5 h-5" />
          ) : (
            <Moon className="w-5 h-5" />
          )}
        </button>

        {/* Notifications */}
        <div className="relative">
          <button
            onClick={() => setShowNotifications()}
            className="relative p-2 hover:bg-slate-100 rounded-lg text-slate-700 transition-colors"
          >
            <Bell className="w-5 h-5" />
            <span className="absolute top-1 right-1 w-2 h-2 bg-danger-500 rounded-full" />
          </button>

            {showNotifications && (
            <div className="absolute right-0 mt-2 w-80 bg-white rounded-lg border border-slate-200 shadow-xl">
              <div className="p-4 border-b border-slate-100">
                <h3 className="font-semibold text-slate-900">Notifications</h3>
              </div>
              <div className="max-h-96 overflow-y-auto">
                {notifications.map((notif) => (
                  <div
                    key={notif.id}
                    className={`p-4 border-b border-slate-100 hover:bg-slate-50 cursor-pointer transition-colors ${
                      notif.unread ? 'bg-slate-50/50' : ''
                    }`}
                  >
                    <div className="flex items-start gap-3">
                      <div className="flex-1 min-w-0">
                        <h4 className="font-medium text-slate-900 text-sm">
                          {notif.title}
                        </h4>
                        <p className="text-xs text-slate-500 mt-1">
                          {notif.description}
                        </p>
                        <p className="text-xs text-slate-400 mt-2">
                          {notif.timestamp}
                        </p>
                      </div>
                      {notif.unread && (
                        <div className="w-2 h-2 bg-accent-600 rounded-full flex-shrink-0 mt-2" />
                      )}
                    </div>
                  </div>
                ))}
              </div>
              <div className="p-3 border-t border-slate-100 text-center">
                <button className="text-xs text-accent-600 hover:text-accent-500">
                  View all notifications
                </button>
              </div>
            </div>
          )}
        </div>

        {/* User Menu */}
          <div className="relative">
          <button
            onClick={() => setShowUserMenu()}
            className="flex items-center gap-3 p-2 hover:bg-slate-100 rounded-lg transition-colors"
          >
            <DefaultAvatar className="w-8 h-8" dark={false} />
            <span className="hidden sm:inline text-sm font-medium text-slate-700">
              {user?.name}
            </span>
          </button>

          {showUserMenu && (
            <div className="absolute right-0 mt-2 w-48 bg-white rounded-lg border border-slate-200 shadow-xl">
              <div className="p-4 border-b border-slate-100">
                <p className="text-sm font-semibold text-slate-900">{user?.name}</p>
                <p className="text-xs text-slate-500">{user?.email}</p>
              </div>
              <div className="p-2 space-y-1">
                <Link
                  to="/profile"
                  className="block px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 rounded-lg transition-colors"
                >
                  My Profile
                </Link>
                <Link
                  to="/settings"
                  className="block px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 rounded-lg transition-colors"
                >
                  Settings
                </Link>
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}

export const LayoutWithSidebar = ({ children }) => {
  const [sidebarOpen, setSidebarOpen] = useToggle(false)

  return (
    <div className="flex h-screen bg-slate-50 text-slate-900">
      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <TopNavBar onSidebarToggle={() => setSidebarOpen()} />
        <main className="flex-1 overflow-auto bg-slate-50">
          {children}
        </main>
      </div>
    </div>
  )
}
