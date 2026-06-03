import { BrowserRouter, Routes, Route, NavLink, useLocation } from 'react-router-dom'
import Dashboard      from './pages/Dashboard'
import Customers      from './pages/Customers'
import CustomerDetail from './pages/CustomerDetail'
import CreateCustomer from './pages/CreateCustomer'
import Accounts       from './pages/Accounts'
import CreateAccount  from './pages/CreateAccount'
import Deposit        from './pages/Deposit'
import Withdraw       from './pages/Withdraw'
import Transfer       from './pages/Transfer'

const PAGE_TITLES = {
  '/':                  ['Dashboard',        'Welcome back'],
  '/customers':         ['Customers',        'Manage your customers'],
  '/customers/new':     ['New Customer',     'Create a customer account'],
  '/accounts':          ['Accounts',         'All bank accounts'],
  '/accounts/new':      ['New Account',      'Open a new bank account'],
  '/transfer':          ['Transfer',         'Move funds between accounts'],
}

function Topbar() {
  const { pathname } = useLocation()
  const key  = Object.keys(PAGE_TITLES).find(k => pathname === k) || pathname
  const info = PAGE_TITLES[key] || ['Details', '']
  return (
    <div className="topbar">
      <div>
        <div className="topbar-title">{info[0]}</div>
        {info[1] && <div className="topbar-sub">{info[1]}</div>}
      </div>
      <div className="text-muted" style={{ fontSize: '0.8rem' }}>
        First National Bank of Java
      </div>
    </div>
  )
}

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-logo">
        <h1>🏦 First National<br />Bank of Java</h1>
        <span>Banking Portal</span>
      </div>
      <nav className="sidebar-nav">
        <div className="sidebar-section">Main</div>
        <NavLink to="/"            end className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
          <span className="nav-icon">📊</span> Dashboard
        </NavLink>
        <NavLink to="/customers"   className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
          <span className="nav-icon">👥</span> Customers
        </NavLink>
        <NavLink to="/accounts"    className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
          <span className="nav-icon">💳</span> Accounts
        </NavLink>

        <div className="sidebar-section">Transactions</div>
        <NavLink to="/transfer"    className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
          <span className="nav-icon">↔️</span> Transfer
        </NavLink>
      </nav>
      <div className="sidebar-footer">© 2025 First National Bank</div>
    </aside>
  )
}

export default function App() {
  return (
    <BrowserRouter>
      <div className="layout">
        <Sidebar />
        <div className="main-content">
          <Topbar />
          <Routes>
            <Route path="/"                       element={<Dashboard />} />
            <Route path="/customers"              element={<Customers />} />
            <Route path="/customers/new"          element={<CreateCustomer />} />
            <Route path="/customers/:id"          element={<CustomerDetail />} />
            <Route path="/accounts"               element={<Accounts />} />
            <Route path="/accounts/new"           element={<CreateAccount />} />
            <Route path="/accounts/:id/deposit"   element={<Deposit />} />
            <Route path="/accounts/:id/withdraw"  element={<Withdraw />} />
            <Route path="/transfer"               element={<Transfer />} />
          </Routes>
        </div>
      </div>
    </BrowserRouter>
  )
}
