import React from 'react'
import { AlertCircle } from 'lucide-react'
import { Link } from 'react-router-dom'
import { Button } from '../components/UI'

const NotFound = () => {
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="text-center max-w-md">
        <AlertCircle className="w-16 h-16 text-danger-400 mx-auto mb-4" />
        <h1 className="text-4xl font-bold text-slate-900 mb-2">404</h1>
        <p className="text-slate-400 mb-6">
          The page you're looking for doesn't exist or has been moved.
        </p>
        <Link to="/dashboard">
          <Button variant="primary">Back to Dashboard</Button>
        </Link>
      </div>
    </div>
  )
}

const Forbidden = () => {
  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="text-center max-w-md">
        <AlertCircle className="w-16 h-16 text-warning-400 mx-auto mb-4" />
        <h1 className="text-4xl font-bold text-slate-900 mb-2">403</h1>
        <p className="text-slate-400 mb-6">
          You don't have permission to access this resource.
        </p>
        <Link to="/dashboard">
          <Button variant="primary">Back to Dashboard</Button>
        </Link>
      </div>
    </div>
  )
}

export { NotFound, Forbidden }
