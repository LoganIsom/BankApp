import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, fmt } from '../api'

export default function Customers() {
  const [customers, setCustomers] = useState([])
  const [query,     setQuery]     = useState('')
  const [loading,   setLoading]   = useState(true)
  const [error,     setError]     = useState(null)
  const navigate = useNavigate()

  const load = (search = '') => {
    setLoading(true)
    const req = search.trim() ? api.searchCustomers(search) : api.getCustomers()
    req.then(setCustomers).catch(e => setError(e.message)).finally(() => setLoading(false))
  }

  useEffect(() => { load() }, [])

  const handleSearch = e => {
    const val = e.target.value
    setQuery(val)
    if (val.length === 0 || val.length >= 2) load(val)
  }

  const handleDelete = async (e, id, name) => {
    e.stopPropagation()
    if (!window.confirm(`Delete customer "${name}" and all their accounts?`)) return
    try {
      await api.deleteCustomer(id)
      setCustomers(prev => prev.filter(c => c.id !== id))
    } catch (err) {
      alert('Error: ' + err.message)
    }
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h2>Customers</h2>
          <p>{customers.length} customer{customers.length !== 1 ? 's' : ''} found</p>
        </div>
        <div className="page-actions">
          <div className="search-wrap">
            <span className="search-icon">🔍</span>
            <input
              className="form-input"
              placeholder="Search by name…"
              value={query}
              onChange={handleSearch}
              style={{ width: 220 }}
            />
          </div>
          <button className="btn btn-primary" onClick={() => navigate('/customers/new')}>
            + New Customer
          </button>
        </div>
      </div>

      {error && <div className="alert alert-error">⚠️ {error}</div>}

      <div className="card">
        {loading ? (
          <div className="loading">⏳ Loading…</div>
        ) : customers.length === 0 ? (
          <div className="empty">
            <div className="empty-icon">👥</div>
            <p>No customers found.</p>
            <button className="btn btn-primary mt-4" onClick={() => navigate('/customers/new')}>
              Create your first customer
            </button>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Accounts</th>
                  <th>Total Balance</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {customers.map(c => {
                  const total = c.accounts?.reduce((s, a) => s + a.balance, 0) || 0
                  return (
                    <tr key={c.id} style={{ cursor: 'pointer' }} onClick={() => navigate(`/customers/${c.id}`)}>
                      <td>
                        <div style={{ fontWeight: 600 }}>{c.name}</div>
                        <div className="text-muted" style={{ fontSize: '0.78rem' }}>ID: {c.id.slice(-8)}</div>
                      </td>
                      <td>{c.email}</td>
                      <td>{c.accounts?.length ?? 0}</td>
                      <td className={`amount ${total > 10000 ? 'amount-positive' : ''}`}>
                        {fmt(total)}
                        {total > 10000 && <span className="badge badge-premium" style={{ marginLeft: 8 }}>⭐ Premium</span>}
                      </td>
                      <td onClick={e => e.stopPropagation()}>
                        <div style={{ display: 'flex', gap: 6 }}>
                          <button className="btn btn-outline btn-sm" onClick={() => navigate(`/customers/${c.id}`)}>
                            View
                          </button>
                          <button className="btn btn-danger btn-sm" onClick={e => handleDelete(e, c.id, c.name)}>
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
