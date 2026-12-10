import { NavLink } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function Navbar() {
  const { user, role, logout } = useAuth()

  return (
    <nav className="navbar">
      <NavLink to="/" className="logo">Freehold</NavLink>
      <div className="nav-links">
        <NavLink to="/goods">Goods</NavLink>
        <NavLink to="/marketplace">Marketplace</NavLink>
        {(role === 'CUSTOMER' || role === 'ADMIN') && (
          <NavLink to="/orders">Orders</NavLink>
        )}
      </div>
      {user && (
        <div className="nav-user">
          {role && <span className="role-badge">{role}</span>}
          <span className="user-email">{user.email}</span>
          <button className="sign-out-btn" onClick={logout}>Sign Out</button>
        </div>
      )}
    </nav>
  )
}
