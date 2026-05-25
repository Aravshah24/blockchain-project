import React from 'react'
import { Truck, MapPin, Calendar, CheckCircle } from 'lucide-react'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, StatusBadge, ProgressBar, Badge } from '../../components/UI'
import { shipmentService } from '../../services/api'
import { useAsync } from '../../hooks/useCustom'
import { formatDate, formatRelativeTime } from '../../utils/helpers'

const ShipmentTracking = () => {
  // Fetch shipments
  const shipments = useAsync(() => shipmentService.getShipments())

  const TimelineStep = ({ step, isActive, isCompleted }) => {
    return (
      <div className="flex gap-4 pb-6 last:pb-0">
        <div className="flex flex-col items-center">
          <div
            className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${
              isCompleted
                ? 'bg-success-500 border-success-500'
                : isActive
                ? 'bg-brand-500 border-brand-500'
                : 'bg-slate-200 border-slate-200'
            }`}
          >
            {isCompleted && <CheckCircle className="w-3 h-3 text-white" />}
          </div>
          <div
                className={`w-0.5 flex-1 my-2 ${
                  isCompleted ? 'bg-success-500' : isActive ? 'bg-brand-500' : 'bg-slate-200'
                }`}
          />
        </div>
            <div className="flex-1 pb-4">
              <h4 className="font-medium text-slate-900">{step.event}</h4>
          {step.date && (
                <p className="text-sm text-slate-500 mt-1">{formatDate(step.date)}</p>
          )}
        </div>
      </div>
    )
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Shipment Tracking
          </h1>
          <p className="text-slate-600">
            Real-time shipment tracking and logistics monitoring
          </p>
        </div>

        {/* Shipments */}
        {shipments.data?.map((shipment) => {
          const activeStep = shipment.timeline.findIndex(
            (t) => t.status === 'in-progress'
          )

          return (
            <Card key={shipment.id} className="p-6">
              {/* Header */}
              <div className="flex items-start justify-between mb-6 pb-6 border-b border-slate-100">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-3 flex-wrap">
                    <Truck className="w-5 h-5 text-brand-400" />
                    <h2 className="text-xl font-semibold text-slate-900">
                      {shipment.id}
                    </h2>
                    <StatusBadge status={shipment.status} />
                    <Badge variant="primary">{shipment.carrier}</Badge>
                  </div>
                    <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mt-4 text-sm">
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Origin
                      </p>
                      <p className="text-slate-900 font-medium mt-1">
                        {shipment.origin}
                      </p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Destination
                      </p>
                      <p className="text-slate-900 font-medium mt-1">
                        {shipment.destination}
                      </p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Order ID
                      </p>
                      <p className="text-slate-900 font-medium mt-1">
                        {shipment.orderId}
                      </p>
                    </div>
                    <div>
                      <p className="text-slate-500 text-xs uppercase">
                        Est. Delivery
                      </p>
                      <p className="text-slate-900 font-medium mt-1">
                        {formatDate(shipment.estimatedDelivery)}
                      </p>
                    </div>
                  </div>
                </div>
                <div className="text-right ml-6">
                  <ProgressBar value={shipment.progress} max={100} />
                  <p className="text-xl font-bold text-slate-900 mt-2">
                    {shipment.progress}%
                  </p>
                </div>
              </div>

              {/* Current Location */}
              <div className="mb-6 p-4 bg-white rounded-lg border border-slate-100">
                <div className="flex items-start gap-3">
                  <MapPin className="w-5 h-5 text-brand-400 flex-shrink-0 mt-0.5" />
                  <div>
                    <h3 className="font-semibold text-slate-900">
                      Current Location
                    </h3>
                    <p className="text-slate-700 mt-1">
                      {shipment.currentLocation}
                    </p>
                    <p className="text-sm text-slate-500 mt-2">
                      Updated {formatRelativeTime('2024-05-23T14:30:00Z')}
                    </p>
                  </div>
                </div>
              </div>

              {/* Timeline */}
              <div className="space-y-1">
                <h3 className="font-semibold text-slate-900 mb-4">
                  Shipment Timeline
                </h3>
                {shipment.timeline.map((step, idx) => (
                  <TimelineStep
                    key={idx}
                    step={step}
                    isActive={idx === activeStep}
                    isCompleted={step.status === 'completed'}
                  />
                ))}
              </div>
            </Card>
          )
        })}
      </div>
    </LayoutWithSidebar>
  )
}

export default ShipmentTracking
