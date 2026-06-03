import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { api, fmt } from '../api'

export default function Withdraw() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [account,  setAccount]  = useState(null)
  const [amount,   setAmount]   = useState('')
  const [receipt,  setReceipt]  = useState(null)
  const [loading,  setLoading]  = useState(true)
  const [saving,   setSaving]   = useState(false)
  const [error,    setError]    = useState(null)

  useEffect(() => {
    api.getAccount(id)
      .then(setAccount)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [id])

  const handleSubmit = async e => {
    e.preventDefault()
    const value = parseFloat(amount)
    if (isNaN(value) || value <= 0) { setError('Please enter a positive amount.'); return }
    setSaving(true); setError(null)
    try {
      const prev = account.balance
      const updated = await api.withdraw(id, value)
      setAccount(updated)
      setReceipt({ prev, amount: value, after: updated.balance })
      setAmount('')
    } catch (err) { setError(err.message) }
    finally { setSaving(false) }
  }

  if (loading) return <div className="loading">⏳ Loading account…</div>
  if (error && !account) return <div className="page"><div className="alert alert-error">⚠️ {error}</div></div>

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Withdraw Funds</h2>
          <p>Remove money from {account.accountNumber}</p>
        </div>
        <button className="btn btn-ghost" onClick={() => navigate(-1)}>← Back</button>
      </div>

      <div className="account-hero">
        <div className="acc-label">ACCOUNT NUMBER</div>
        <div className="acc-number">{account.accountNumber}</div>
        <div className="acc-balance">{fmt(account.balance)}</div>
        <div className="acc-type">{account.accountType} ACCOUNT</div>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}

      {receipt && (
        <div className="alert alert-success">
          ✓ Withdrawal of {fmt(receipt.amount)} successful!
        </div>
      )}

      <div className="form-card">
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            <div className="form-group">
              <label className="form-label">Withdrawal Amount *</label>
              <input
                className="form-input"
                type="number"
                min="0.01"
                step="0.01"
                placeholder="e.g. 100.00"
                value={amount}
                onChange={e => setAmount(e.target.value)}
                required
              />
              <div className="form-hint">Available balance: {fmt(account.balance)}</div>
            </div>

            <div className="form-actions">
              <button type="submit" className="btn btn-warning btn-lg" disabled={saving}>
                {saving ? 'Processing…' : '💸 Withdraw'}
              </button>
              <button type="button" className="btn btn-ghost" onClick={() => navigate(-1)}>Cancel</button>
            </div>
          </div>
        </form>

        {receipt && (
          <div className="receipt">
            <h4>Transaction Receipt</h4>
            <div className="receipt-row"><span>Account</span><span>{account.accountNumber}</span></div>
            <div className="receipt-row"><span>Type</span><span>{account.accountType}</span></div>
            <div className="receipt-row"><span>Previous Balance</span><span>{fmt(receipt.prev)}</span></div>
            <div className="receipt-row"><span>Withdrawn</span><span>-{fmt(receipt.amount)}</span></div>
            <div className="receipt-row"><span>New Balance</span><span>{fmt(receipt.after)}</span></div>
          </div>
        )}
      </div>
    </div>
  )
}
