import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../contexts/AuthContext'

export function Header() {
  const { currentUser, isAuthenticated, logout } = useAuth()

  return (
    <header className="site-header">
      <Link className="brand" to="/">
        Travel Agency
      </Link>

      <nav className="main-nav" aria-label="Main navigation">
        <NavLink to="/">Каталог</NavLink>
        {isAuthenticated && <NavLink to="/dashboard">Кабінет</NavLink>}
      </nav>

      <div className="header-actions">
        {isAuthenticated ? (
          <>
            <div className="header-balance">
              <span className="balance-value">${(currentUser.balance || 0).toFixed(2)}</span>
            </div>
            <span className="user-chip">{currentUser.username}</span>
            <button className="ghost-button" type="button" onClick={logout}>
              Вийти
            </button>
          </>
        ) : (
          <>
            <Link className="ghost-button" to="/login">
              Увійти
            </Link>
            <Link className="primary-button" to="/register">
              Реєстрація
            </Link>
          </>
        )}
      </div>
    </header>
  )
}

