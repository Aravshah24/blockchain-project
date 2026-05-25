import React, { forwardRef } from 'react'
import classNames from 'classnames'

// Button Component
export const Button = forwardRef(
  (
    {
      children,
      variant = 'primary',
      size = 'md',
      disabled = false,
      isLoading = false,
      className = '',
      ...props
    },
    ref
  ) => {
    const variantClasses = {
      primary: 'btn-primary',
      secondary: 'btn-secondary',
      danger: 'btn-danger',
      success: 'btn-success',
    }

    const sizeClasses = {
      sm: 'btn-sm',
      md: 'btn',
      lg: 'btn-lg',
    }

    return (
      <button
        ref={ref}
        disabled={disabled || isLoading}
        className={classNames('btn', variantClasses[variant], sizeClasses[size], className)}
        {...props}
      >
        {isLoading ? (
          <span className="inline-flex items-center gap-2">
            <span className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
            Loading...
          </span>
        ) : (
          children
        )}
      </button>
    )
  }
)

Button.displayName = 'Button'

// Input Component
export const Input = forwardRef(
  ({ label, error, className = '', ...props }, ref) => {
    return (
      <div className="w-full">
        {label && (
          <label className="block text-sm font-medium text-slate-700 mb-2">
            {label}
          </label>
        )}
        <input
          ref={ref}
          className={classNames('input', error && 'input-error', className)}
          {...props}
        />
        {error && <p className="text-danger-400 text-xs mt-1">{error}</p>}
      </div>
    )
  }
)

Input.displayName = 'Input'

// Textarea Component
export const Textarea = forwardRef(
  ({ label, error, className = '', ...props }, ref) => {
    return (
      <div className="w-full">
        {label && (
          <label className="block text-sm font-medium text-slate-700 mb-2">
            {label}
          </label>
        )}
        <textarea
          ref={ref}
          className={classNames('input', error && 'input-error', className)}
          {...props}
        />
        {error && <p className="text-danger-400 text-xs mt-1">{error}</p>}
      </div>
    )
  }
)

Textarea.displayName = 'Textarea'

// Select Component
export const Select = forwardRef(
  ({ label, options = [], error, className = '', ...props }, ref) => {
    return (
      <div className="w-full">
        {label && (
          <label className="block text-sm font-medium text-slate-700 mb-2">
            {label}
          </label>
        )}
        <select
          ref={ref}
          className={classNames(
            'input',
            error && 'input-error',
            className
          )}
          {...props}
        >
          {options.map((option) => (
            <option key={option.value} value={option.value}>
              {option.label}
            </option>
          ))}
        </select>
        {error && <p className="text-danger-400 text-xs mt-1">{error}</p>}
      </div>
    )
  }
)

Select.displayName = 'Select'

// Card Component
export const Card = ({ children, className = '', ...props }) => {
  return (
    <div className={classNames('card', className)} {...props}>
      {children}
    </div>
  )
}

// Badge Component
export const Badge = ({ children, variant = 'primary', className = '', ...props }) => {
  const variantClasses = {
    primary: 'badge-primary',
    success: 'badge-success',
    warning: 'badge-warning',
    danger: 'badge-danger',
  }

  return (
    <span className={classNames('badge', variantClasses[variant], className)} {...props}>
      {children}
    </span>
  )
}

// Status Badge Component
export const StatusBadge = ({ status, className = '', ...props }) => {
  const statusStyles = {
    'Active': 'bg-success-500/20 text-success-300 border border-success-500/30',
    'Completed': 'bg-success-500/20 text-success-300 border border-success-500/30',
    'Verified': 'bg-success-500/20 text-success-300 border border-success-500/30',
    'Pending Approval': 'bg-warning-500/20 text-warning-300 border border-warning-500/30',
    'Processing': 'bg-warning-500/20 text-warning-300 border border-warning-500/30',
    'Pending': 'bg-warning-500/20 text-warning-300 border border-warning-500/30',
    'Rejected': 'bg-danger-500/20 text-danger-300 border border-danger-500/30',
    'In Transit': 'bg-brand-500/20 text-brand-300 border border-brand-500/30',
    'Flagged': 'bg-danger-500/20 text-danger-300 border border-danger-500/30',
  }

  return (
    <span
      className={classNames(
        'status-badge',
        statusStyles[status] || 'bg-slate-500/20 text-slate-300 border border-slate-500/30',
        className
      )}
      {...props}
    >
      {status}
    </span>
  )
}

// Checkbox Component
export const Checkbox = forwardRef(
  ({ label, className = '', ...props }, ref) => {
    return (
      <label className="flex items-center gap-3 cursor-pointer">
        <input
          ref={ref}
          type="checkbox"
          className={classNames(
            'w-4 h-4 rounded border border-slate-300 bg-white checked:bg-accent-500 checked:border-accent-500 cursor-pointer',
            className
          )}
          {...props}
        />
        {label && <span className="text-sm text-slate-700">{label}</span>}
      </label>
    )
  }
)

Checkbox.displayName = 'Checkbox'

// Radio Component
export const Radio = forwardRef(
  ({ label, className = '', ...props }, ref) => {
    return (
      <label className="flex items-center gap-3 cursor-pointer">
        <input
          ref={ref}
          type="radio"
          className={classNames(
            'w-4 h-4 border-2 border-slate-300 bg-white checked:bg-accent-500 checked:border-accent-500 cursor-pointer',
            className
          )}
          {...props}
        />
        {label && <span className="text-sm text-slate-700">{label}</span>}
      </label>
    )
  }
)

Radio.displayName = 'Radio'

// Divider Component
export const Divider = ({ className = '', ...props }) => {
  return <div className={classNames('border-t border-slate-200', className)} {...props} />
}

// Loading Skeleton Component
export const Skeleton = ({ className = '', ...props }) => {
  return (
    <div
      className={classNames(
        'bg-slate-100 rounded-lg animate-pulse',
        className
      )}
      {...props}
    />
  )
}

// Alert Component
export const Alert = ({ variant = 'info', title, children, className = '', onClose, ...props }) => {
  const variantClasses = {
    info: 'bg-brand-500/10 border-brand-500/30 text-brand-300',
    success: 'bg-success-500/10 border-success-500/30 text-success-300',
    warning: 'bg-warning-500/10 border-warning-500/30 text-warning-300',
    danger: 'bg-danger-500/10 border-danger-500/30 text-danger-300',
  }

  return (
    <div
      className={classNames(
        'rounded-lg border p-4',
        variantClasses[variant],
        className
      )}
      {...props}
    >
      <div className="flex items-start justify-between">
        <div>
          {title && <h4 className="font-semibold mb-1">{title}</h4>}
          {children}
        </div>
        {onClose && (
          <button
            onClick={onClose}
            className="text-current hover:opacity-75 transition-opacity"
          >
            ✕
          </button>
        )}
      </div>
    </div>
  )
}

// Spinner Component
export const Spinner = ({ size = 'md', className = '', ...props }) => {
  const sizeClasses = {
    sm: 'w-4 h-4',
    md: 'w-8 h-8',
    lg: 'w-12 h-12',
  }

  return (
    <div
      className={classNames(
        'border-2 border-slate-200 border-t-accent-500 rounded-full animate-spin',
        sizeClasses[size],
        className
      )}
      {...props}
    />
  )
}

// Progress Bar Component
export const ProgressBar = ({ value, max = 100, className = '', ...props }) => {
  const percentage = (value / max) * 100

  return (
    <div
      className={classNames(
        'w-full h-2 bg-slate-200 rounded-full overflow-hidden',
        className
      )}
      {...props}
    >
      <div
        className="h-full bg-gradient-to-r from-brand-500 to-brand-400 transition-all duration-300"
        style={{ width: `${percentage}%` }}
      />
    </div>
  )
}
