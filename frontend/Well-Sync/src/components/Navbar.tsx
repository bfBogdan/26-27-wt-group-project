import { NavLink } from 'react-router'
import './Navbar.css'

const pages = [
  { to: '/', label: 'Today', icon: '\u{F00F6}' },
  { to: '/habits', label: 'Habits', icon: '\u{F0756}' },
  { to: '/history', label: 'History', icon: '\u{F02DA}' },
  { to: '/more', label: 'More', icon: '\u{F01D8}' },
]

export default function Navbar() {
  return (
    <nav className="navbar" aria-label="Main navigation">
      {pages.map(({ to, label, icon }) => (
        <NavLink key={to} to={to} end={to === '/'}>
          <span className="navbar__icon" aria-hidden="true">{icon}</span>
          <span>{label}</span>
        </NavLink>
      ))}
    </nav>
  )
}
