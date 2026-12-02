import { NavLink } from 'react-router'

export default function Navbar() {
  return (
    <nav>
      <NavLink to="/">Home</NavLink>
      <NavLink to="/habits">Habits</NavLink>
    </nav>
  )
}2