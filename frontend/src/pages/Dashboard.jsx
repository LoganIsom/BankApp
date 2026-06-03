import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, fmt } from '../api'

export default function Dashboard() {
  const [customers, setCustomers] = useState([])
  const [accounts,  setAccounts]  = useState([])
  const [premium,   setPremium]   = useState([])
  const [loading,   setLoading]   = useState(true)
  const [error,     setError]     = useState(null)
  const navigate = useNavigate()

  useEffect(() => {
    Promise.all([api.getCustomers(), api.getAccounts(), api.getPremiumCustomers()])
      .then(([c, a, p]) => { setCustomers(c); setAccounts(a); setPremium(p) })
      .catch(e => setError(e.message))
      .finally(() => setLoading(false))
  }, [])

  const totalBalance = accounts.reduce((sum, a) => sum + a.balance, 0)

  if (loading) return <div className="loading">⏳ Loading dashboard…</div>
  if (error)   return <div className="page"><div className="alert alert-error">⚠️ {error}</div></div>

  return (
    <div className="page">
      {/* Stats */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon blue">👥</div>
          <div>
            <div className="stat-value">{customers.length}</div>
            <div className="stat-label">Total Customers</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon purple">💳</div>
          <div>
            <div className="stat-value">{accounts.length}</div>
            <div className="stat-label">Total Accounts</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon green">💰</div>
          <div>
            <div className="stat-value">{fmt(totalBalance)}</div>
            <div className="stat-label">Assets Under Management</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon amber">⭐</div>
          <div>
            <div className="stat-value">{premium.length}</div>
            <div className="stat-label">Premium Customers</div>
          </div>
        </div>
      </div>

      {/* Quick Actions */}
      <div className="card" style={{ marginBottom: 24 }}>
        <div className="card-title">Quick Actions</div>
        <div style={{ display: 'flex', gap: 12, flexWrap: 'wrap' }}>
          <button className="btn btn-primary"  onClick={() => navigate('/customers/new')}>+ New Customer</button>
          <button className="btn btn-outline"  onClick={() => navigate('/accounts/new')}>+ New Account</button>
          <button className="btn btn-ghost"    onClick={() => navigate('/transfer')}>↔️ Transfer Funds</button>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 24 }}>
        {/* Recent Customers */}
        <div className="card">
          <div className="card-title">Recent Customers</div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Name</th><th>Accounts</th><th>Balance</th></tr>
              </thead>
              <tbody>
                {customers.slice(0, 5).map(c => (
                  <tr key={c.id} style={{ cursor: 'pointer' }} onClick={() => navigate(`/customers/${c.id}`)}>
                    <td>
                      <div style={{ fontWeight: 600 }}>{c.name}</div>
                      <div className="text-muted">{c.email}</div>
                    </td>
                    <td>{c.accounts?.length ?? 0}</td>
                    <td className={`amount ${(c.accounts?.reduce((s,a)=>s+a.balance,0)||0) > 0 ? 'amount-positive' : ''}`}>
                      {fmt(c.accounts?.reduce((s, a) => s + a.balance, 0) || 0)}
                    </td>
                  </tr>
                ))}
                {customers.length === 0 && (
                  <tr><td colSpan={3} className="empty"><div>No customers yet</div></td></tr>
                )}
              </tbody>
            </table>
          </div>
          {customers.length > 5 && (
            <button className="btn btn-ghost btn-sm mt-4" onClick={() => navigate('/customers')}>
              View all {customers.length} customers →
            </button>
          )}
        </div>

        {/* Recent Accounts */}
        <div className="card">
          <div className="card-title">Recent Accounts</div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Account #</th><th>Type</th><th>Balance</th></tr>
              </thead>
              <tbody>
                {accounts.slice(0, 5).map(a => (
                  <tr key={a.id}>
                    <td style={{ fontWeight: 600 }}>{a.accountNumber}</td>
                    <td>
                      <span className={`badge badge-${a.accountType?.toLowerCase()}`}>
                        {a.accountType}
                      </span>
                    </td>
                    <td className="amount amount-positive">{fmt(a.balance)}</td>
                  </tr>
                ))}
                {accounts.length === 0 && (
                  <tr><td colSpan={3} className="empty"><div>No accounts yet</div></td></tr>
                )}
              </tbody>
            </table>
          </div>
          {accounts.length > 5 && (
            <button className="btn btn-ghost btn-sm mt-4" onClick={() => navigate('/accounts')}>
              View all {accounts.length} accounts →
            </button>
          )}
        </div>
      </div>
    </div>
  )
}
