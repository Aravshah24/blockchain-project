import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ChevronRight, Upload, Check } from 'lucide-react'
import { motion, AnimatePresence } from 'framer-motion'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, Input, Select, Textarea, ProgressBar } from '../../components/UI'
import { tradeService } from '../../services/api'
import { useForm } from '../../hooks/useCustom'

const CreateTradeContract = () => {
  const navigate = useNavigate()
  const [step, setStep] = useState(1)
  const [loading, setLoading] = useState(false)

  const { values, handleChange, setValues, resetForm } = useForm(
    {
      importer: '',
      exporter: '',
      productDetails: '',
      shipmentValue: '',
      invoiceNumber: '',
      financingBank: '',
      settlementBank: '',
      shipmentDeadline: '',
      locId: '',
      description: '',
    },
    null
  )

  const banks = [
    'HSBC',
    'Standard Chartered',
    'Citibank',
    'DBS',
    'Emirates NBD',
    'ADIB',
  ]

  const handleNextStep = () => {
    if (step < 3) setStep(step + 1)
  }

  const handlePreviousStep = () => {
    if (step > 1) setStep(step - 1)
  }

  const handleSubmit = async () => {
    setLoading(true)
    try {
      const payload = {
        ...values,
        importerName: values.importer,
        exporterName: values.exporter,
      }
      await tradeService.createTrade(payload)
      alert('Trade contract created successfully!')
      navigate('/trade/contracts')
    } catch (error) {
      console.error('Error creating trade:', error)
      alert('Failed to create trade contract')
    } finally {
      setLoading(false)
    }
  }

  const progress = (step / 3) * 100

  const steps = [
    { number: 1, label: 'Parties' },
    { number: 2, label: 'Details' },
    { number: 3, label: 'Review' },
  ]

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 max-w-4xl mx-auto space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Create Trade Contract
          </h1>
          <p className="text-slate-600">
            Set up a new trade finance contract with multi-step verification
          </p>
        </div>

        {/* Progress Indicator */}
        <Card className="p-6">
          <div className="space-y-4">
            <ProgressBar value={progress} max={100} />
            <div className="flex items-center justify-between">
              {steps.map((s) => (
                <div
                  key={s.number}
                  className={`flex flex-col items-center gap-2 flex-1 ${
                    s.number < steps.length ? 'pb-4' : ''
                  }`}
                >
                  <div
                    className={`w-10 h-10 rounded-full flex items-center justify-center font-semibold transition-colors ${
                      step >= s.number
                        ? 'bg-brand-600 text-white'
                        : 'bg-slate-50 text-slate-700'
                    }`}
                  >
                    {step > s.number ? <Check className="w-5 h-5" /> : s.number}
                  </div>
                  <span
                    className={`text-sm font-medium ${
                      step >= s.number ? 'text-slate-900' : 'text-slate-500'
                    }`}
                  >
                    {s.label}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </Card>

        {/* Form Steps */}
        <AnimatePresence mode="wait">
          <motion.div
            key={step}
            initial={{ opacity: 0, x: 20 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -20 }}
            transition={{ duration: 0.3 }}
          >
            <Card className="p-8">
              {/* Step 1: Parties */}
              {step === 1 && (
                <div className="space-y-6">
                  <div>
                      <h2 className="text-xl font-semibold text-slate-900 mb-6">
                      Trade Parties
                    </h2>
                    <div className="space-y-5">
                      <Input
                        label="Importer Name"
                        placeholder="Enter importer company name"
                        name="importer"
                        value={values.importer}
                        onChange={handleChange}
                      />
                      <Input
                        label="Exporter Name"
                        placeholder="Enter exporter company name"
                        name="exporter"
                        value={values.exporter}
                        onChange={handleChange}
                      />
                      <Textarea
                        label="Trade Description"
                        placeholder="Describe the trade agreement and terms"
                        name="description"
                        value={values.description}
                        onChange={handleChange}
                        rows={4}
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* Step 2: Details */}
              {step === 2 && (
                <div className="space-y-6">
                  <div>
                    <h2 className="text-xl font-semibold text-slate-900 mb-6">
                      Contract Details
                    </h2>
                    <div className="space-y-5">
                      <Input
                        label="Product Details"
                        placeholder="e.g., Electronics Components"
                        name="productDetails"
                        value={values.productDetails}
                        onChange={handleChange}
                      />
                      <Input
                        label="Shipment Value (USD)"
                        placeholder="e.g., 450000"
                        type="number"
                        name="shipmentValue"
                        value={values.shipmentValue}
                        onChange={handleChange}
                      />
                      <Input
                        label="Invoice Number"
                        placeholder="e.g., INV-2024-891"
                        name="invoiceNumber"
                        value={values.invoiceNumber}
                        onChange={handleChange}
                      />
                      <Input
                        label="Letter of Credit ID"
                        placeholder="e.g., LC-2024-001"
                        name="locId"
                        value={values.locId}
                        onChange={handleChange}
                      />
                      <Input
                        label="Shipment Deadline"
                        type="date"
                        name="shipmentDeadline"
                        value={values.shipmentDeadline}
                        onChange={handleChange}
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* Step 3: Banks */}
              {step === 3 && (
                <div className="space-y-6">
                  <div>
                    <h2 className="text-xl font-semibold text-slate-900 mb-6">
                      Banks & Review
                    </h2>
                    <div className="space-y-5">
                      <Select
                        label="Financing Bank"
                        options={banks.map((bank) => ({
                          label: bank,
                          value: bank,
                        }))}
                        name="financingBank"
                        value={values.financingBank}
                        onChange={handleChange}
                      />
                      <Select
                        label="Settlement Bank"
                        options={banks.map((bank) => ({
                          label: bank,
                          value: bank,
                        }))}
                        name="settlementBank"
                        value={values.settlementBank}
                        onChange={handleChange}
                      />

                      {/* Review Summary */}
                      <div className="mt-8 pt-8 border-t border-slate-100">
                        <h3 className="font-semibold text-slate-900 mb-4">
                          Review Summary
                        </h3>
                        <div className="grid grid-cols-2 gap-4 text-sm">
                          <div className="p-3 bg-white rounded-lg border border-slate-100">
                            <p className="text-slate-500">Importer</p>
                            <p className="text-slate-900 font-medium mt-1">
                              {values.importer || 'Not provided'}
                            </p>
                          </div>
                          <div className="p-3 bg-white rounded-lg border border-slate-100">
                            <p className="text-slate-500">Exporter</p>
                            <p className="text-slate-900 font-medium mt-1">
                              {values.exporter || 'Not provided'}
                            </p>
                          </div>
                          <div className="p-3 bg-white rounded-lg border border-slate-100">
                            <p className="text-slate-500">Value</p>
                            <p className="text-slate-900 font-medium mt-1">
                              ${values.shipmentValue || '0'}
                            </p>
                          </div>
                          <div className="p-3 bg-white rounded-lg border border-slate-100">
                            <p className="text-slate-500">Financing Bank</p>
                            <p className="text-slate-900 font-medium mt-1">
                              {values.financingBank || 'Not selected'}
                            </p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* File Upload Section */}
              {step === 3 && (
                <div className="mt-8 pt-8 border-t border-slate-100">
                  <h3 className="font-semibold text-slate-900 mb-4">
                    Upload Supporting Documents
                  </h3>
                  <div className="border-2 border-dashed border-slate-200 rounded-lg p-8 text-center hover:border-brand-500/50 transition-colors cursor-pointer">
                    <Upload className="w-8 h-8 text-slate-400 mx-auto mb-2" />
                    <p className="text-slate-500 font-medium">
                      Drag and drop documents here
                    </p>
                    <p className="text-xs text-slate-500 mt-1">
                      PDF, DOC, XLS files up to 10MB
                    </p>
                  </div>
                </div>
              )}
            </Card>
          </motion.div>
        </AnimatePresence>

        {/* Action Buttons */}
        <div className="flex gap-4 justify-between">
          <Button
            variant="secondary"
            onClick={handlePreviousStep}
            disabled={step === 1}
          >
            Previous
          </Button>
          <div className="flex gap-4">
            <Button variant="secondary" onClick={() => navigate(-1)}>
              Cancel
            </Button>
            {step < 3 ? (
              <Button variant="primary" onClick={handleNextStep}>
                Next <ChevronRight className="w-4 h-4" />
              </Button>
            ) : (
              <Button
                variant="primary"
                onClick={handleSubmit}
                isLoading={loading}
              >
                Create Contract
              </Button>
            )}
          </div>
        </div>
      </div>
    </LayoutWithSidebar>
  )
}

export default CreateTradeContract
