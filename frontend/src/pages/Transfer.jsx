import { useEffect, useState } from 'react'
import { api, fmt } from '../api'

export default function Transfer() {
  const [accounts,  setAccounts]  = useState([])
  const [customers, setCustomers] = useState({})
  const [form,      setForm]      = useState({ fromId: '', toId: '', amount: '' })
  const [receipt,   setReceipt]   = useState(null)
  const [loading,   setLoading]   = useState(true)
  const [saving,    setSaving]    = useState(false)
  const [error,     setError]     = useState(null)

  useEffect(() => {
    Promise.all([api.getAccounts(), api.getCustomers()])
      .then(([accs, custs]) => {
        setAccounts(accs)
        const map = {}
        custs.forEach(c => { map[c.id] = c.name })
        setCustomers(map)
      })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const set = field => e => setForm(f => ({ ...f, [field]: e.target.value }))

  const handleSubmit = async e => {
    e.preventDefault()
    if (!form.fromId || !form.toId) { setError('Please select both accounts.'); return }
    if (form.fromId === form.toId)  { setError('Source and destination must differ.'); return }
    const amount = parseFloat(form.amount)
    if (isNaN(amount) || amount <= 0) { setError('Please enter a positive amount.'); return }

    setSaving(true); setError(null); setReceipt(null)
    try {
      await api.transfer(form.fromId, form.toId, amount)
      const [updatedAccounts] = await Promise.all([api.getAccounts()])
      setAccounts(updatedAccounts)

      const from = accounts.find(a => a.id === form.fromId)
      const to   = accounts.find(a => a.id === form.toId)
      setReceipt({ from, to, amount })
      setForm(f => ({ ...f, amount: '' }))
    } catch (err) { setError(err.message) }
    finally { setSaving(false) }
  }

  const fromAccount = accounts.find(a => a.id === form.fromId)
  const toAccount   = accounts.find(a => a.id === form.toId)

  const accountLabel = a => {
    if (!a) return ''
    const owner = customers[a.customerId] || 'Unknown'
    return `${a.accountNumber} — ${a.accountType} (${owner}) · ${fmt(a.balance)}`
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Transfer Funds</h2>
          <p>Move money between accounts</p>
        </div>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}
      {receipt && (
        <div className="alert alert-success">
          ✓ Transferred {fmt(receipt.amount)} from {receipt.from?.accountNumber} → {receipt.to?.accountNumber}
        </div>
      )}

      {loading ? <div className="loading">⏳ Loading accounts…</div> : (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24, alignItems: 'start' }}>
          <div className="form-card">
            <form onSubmit={handleSubmit}>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
                <div className="form-group">
                  <label className="form-label">From Account *</label>
                  <select className="form-select" value={form.fromId} onChange={set('fromId')} required>
                    <option value="">— Select source account —</option>
                    {accounts.map(a => (
                      <option key={a.id} value={a.id} disabled={a.id === form.toId}>
                        {accountLabel(a)}
                      </option>
                    ))}
                  </select>
                  {fromAccount && (
                    <div className="form-hint">Available: {fmt(fromAccount.balance)}</div>
                  )}
                </div>

                <div style={{ textAlign: 'center', fontSize: '1.5rem', color: '#94a3b8' }}>↓</div>

                <div className="form-group">
                  <label className="form-label">To Account *</label>
                  <select className="form-select" value={form.toId} onChange={set('toId')} required>
                    <option value="">— Select destination account —</option>
                    {accounts.map(a => (
                      <option key={a.id} value={a.id} disabled={a.id === form.fromId}>
                        {accountLabel(a)}
                      </option>
                    ))}
                  </select>
                  {toAccount && (
                    <div className="form-hint">Current balance: {fmt(toAccount.balance)}</div>
                  )}
                </div>

                <div className="form-group">
                  <label className="form-label">Amount *</label>
                  <input
                    className="form-input"
                    type="number"
                    min="0.01"
                    step="0.01"
                    placeholder="e.g. 500.00"
                    value={form.amount}
                    onChange={set('amount')}
                    required
                  />
                </div>

                <button type="submit" className="btn btn-primary btn-lg" disabled={saving}>
                  {saving ? 'Transferring…' : '↔️ Transfer Funds'}
                </button>
              </div>
            </form>
          </div>

          {/* Summary panel */}
          <div>
            {receipt && (
              <div className="card">
                <div className="card-title">Last Transfer Receipt</div>
                <div className="receipt" style={{ marginTop: 0 }}>
                  <h4>Receipt</h4>
                  <div className="receipt-row"><span>From</span><span>{receipt.from?.accountNumber}</span></div>
                  <div className="receipt-row"><span>To</span><span>{receipt.to?.accountNumber}</span></div>
                  <div className="receipt-row"><span>Amount Transferred</span><span>{fmt(receipt.amount)}</span></div>
                </div>
              </div>
            )}

            {!receipt && (
              <div className="card">
                <div className="card-title">How Transfers Work</div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12, color: '#64748b', fontSize: '0.875rem' }}>
                  <div>1️⃣ Select the account to transfer <strong>from</strong></div>
                  <div>2️⃣ Select the account to transfer <strong>to</strong></div>
                  <div>3️⃣ Enter the amount and confirm</div>
                  <div>⚡ Transfers are instant and cannot be reversed</div>
                </div>
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  )
}
