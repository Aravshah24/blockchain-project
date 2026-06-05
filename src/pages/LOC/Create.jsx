import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Shield, ChevronRight, Check } from 'lucide-react'
import { LayoutWithSidebar } from '../../components/Layout'
import { Card, Button, Input, Select } from '../../components/UI'
import { locService, tradeService } from '../../services/api'
import { useForm } from '../../hooks/useCustom'

const CreateLetterOfCredit = () => {
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [trades, setTrades] = useState([])
  const [loadingTrades, setLoadingTrades] = useState(false)

  // Fetch approved trades to allow linking
  useEffect(() => {
    const fetchTrades = async () => {
      setLoadingTrades(true)
      try {
        const res = await tradeService.getTrades()
        // Filter trades that are approved but do not have an LoC yet
        const approvedTrades = (res.data || []).filter(
          (t) => t.status.toLowerCase() === 'trade approved' && !t.locId
        )
        setTrades(approvedTrades)
      } catch (err) {
        console.error('Error fetching trades:', err)
      } finally {
        setLoadingTrades(false)
      }
    }
    fetchTrades()
  }, [])

  const { values, handleChange, setValues } = useForm(
    {
      tradeId: '',
      locNumber: '',
      applicant: '',
      beneficiary: '',
      issuingBank: '',
      advisingBank: '',
      amount: '',
      currency: 'USD',
      expiryDate: '',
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

  // Auto-fill form values when a trade is selected
  const handleTradeChange = (e) => {
    const tradeUuid = e.target.value
    if (!tradeUuid) {
      setValues({
        tradeId: '',
        locNumber: '',
        applicant: '',
        beneficiary: '',
        issuingBank: '',
        advisingBank: '',
        amount: '',
        currency: 'USD',
        expiryDate: '',
      })
      return
    }

    const selectedTrade = trades.find((t) => t.uuid === tradeUuid)
    if (selectedTrade) {
      // Clean amount from dollar signs and commas
      const rawVal = selectedTrade.shipmentValue
        ? selectedTrade.shipmentValue.replace(/[^0-9.]/g, '')
        : ''

      // Default expiry date: shipment deadline plus 3 months
      let expDate = ''
      if (selectedTrade.shipmentDeadline) {
        const deadline = new Date(selectedTrade.shipmentDeadline)
        deadline.setMonth(deadline.getMonth() + 3)
        expDate = deadline.toISOString().split('T')[0]
      }

      setValues({
        tradeId: selectedTrade.uuid,
        locNumber: 'LC-' + Date.now(),
        applicant: selectedTrade.importer || '',
        beneficiary: selectedTrade.exporter || '',
        issuingBank: selectedTrade.financingBank || '',
        advisingBank: selectedTrade.settlementBank || '',
        amount: rawVal,
        currency: selectedTrade.currency || 'USD',
        expiryDate: expDate,
      })
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!values.applicant || !values.beneficiary || !values.amount || !values.issuingBank) {
      alert('Please fill in all required fields.')
      return
    }

    setLoading(true)
    try {
      // If a trade is selected, we want to call the trade-specific endpoint or link them.
      // The backend has POST /api/trades/{id}/request-loc which takes the trade contract ID and generates the LoC!
      // This is exactly what the user flow Slide 2 & Slide 5 describes:
      // "Importer Requests LoC from Trade" -> complete lifecycle of LoC.
      // So if tradeId is selected, we should call tradeService.requestLoc(tradeId)!
      // Otherwise, we create a standalone LoC via locService.createLOC(values).
      if (values.tradeId) {
        await tradeService.requestLoc(values.tradeId)
        alert('Letter of Credit requested successfully for the selected Trade!')
      } else {
        await locService.createLOC(values)
        alert('Standalone Letter of Credit requested successfully!')
      }
      navigate('/loc')
    } catch (error) {
      console.error('Error requesting LoC:', error)
      alert(error.response?.data?.message || 'Failed to request Letter of Credit')
    } finally {
      setLoading(false)
    }
  }

  return (
    <LayoutWithSidebar>
      <div className="p-6 lg:p-8 max-w-4xl mx-auto space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 mb-2">
            Request Letter of Credit
          </h1>
          <p className="text-slate-600">
            Request a new Letter of Credit to guarantee payment for a trade contract.
          </p>
        </div>

        <Card className="p-8">
          <form onSubmit={handleSubmit} className="space-y-6">
            <h2 className="text-xl font-semibold text-slate-900 border-b border-slate-100 pb-2 mb-4 flex items-center gap-2">
              <Shield className="w-5 h-5 text-brand-600" />
              Application Details
            </h2>

            {/* Link to Trade Option */}
            <div className="bg-slate-50 p-4 rounded-lg border border-slate-200">
              <Select
                label="Link to Approved Trade Contract (Optional)"
                options={[
                  { label: loadingTrades ? 'Loading trades...' : '-- Choose an approved trade to auto-fill --', value: '' },
                  ...trades.map((t) => ({
                    label: `${t.id} - ${t.productDetails} ($${t.shipmentValue})`,
                    value: t.uuid,
                  })),
                ]}
                name="tradeId"
                value={values.tradeId}
                onChange={handleTradeChange}
              />
              <p className="text-xs text-slate-500 mt-2">
                Selecting an approved trade will auto-populate the Letter of Credit details.
              </p>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
              <Input
                label="Letter of Credit Number"
                placeholder="Auto-generated or enter custom number"
                name="locNumber"
                value={values.locNumber}
                onChange={handleChange}
              />
              <Input
                label="Currency"
                placeholder="e.g. USD"
                name="currency"
                value={values.currency}
                onChange={handleChange}
              />
              <Input
                label="Applicant (Importer)"
                placeholder="Enter importer company name"
                name="applicant"
                value={values.applicant}
                onChange={handleChange}
                required
              />
              <Input
                label="Beneficiary (Exporter)"
                placeholder="Enter exporter company name"
                name="beneficiary"
                value={values.beneficiary}
                onChange={handleChange}
                required
              />
              <Input
                label="Amount"
                placeholder="e.g. 450000"
                type="number"
                name="amount"
                value={values.amount}
                onChange={handleChange}
                required
              />
              <Input
                label="Expiry Date"
                type="date"
                name="expiryDate"
                value={values.expiryDate}
                onChange={handleChange}
                required
              />
              <Select
                label="Issuing Bank (Financing Bank)"
                options={[
                  { label: '-- Select Bank --', value: '' },
                  ...banks.map((bank) => ({ label: bank, value: bank })),
                ]}
                name="issuingBank"
                value={values.issuingBank}
                onChange={handleChange}
                required
              />
              <Select
                label="Advising Bank (Settlement Bank)"
                options={[
                  { label: '-- Select Bank --', value: '' },
                  ...banks.map((bank) => ({ label: bank, value: bank })),
                ]}
                name="advisingBank"
                value={values.advisingBank}
                onChange={handleChange}
                required
              />
            </div>

            <div className="flex gap-4 justify-end pt-6 border-t border-slate-100 mt-6">
              <Button type="button" variant="secondary" onClick={() => navigate('/loc')}>
                Cancel
              </Button>
              <Button type="submit" variant="primary" isLoading={loading}>
                Submit LoC Application
              </Button>
            </div>
          </form>
        </Card>
      </div>
    </LayoutWithSidebar>
  )
}

export default CreateLetterOfCredit
