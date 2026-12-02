import { useEffect, useState } from 'react'
import { NavLink } from 'react-router'
import './Navbar.css'

type Mode = 'light' | 'dark'

const palettes = {
  green: 'Green',
  blue: 'Blue',
  ember: 'Ember',
  neutral: 'Neutral',
} as const

type Palette = keyof typeof palettes
type Theme = { mode: Mode; palette: Palette }
const themeCookieName = 'wellsync-theme'
const themeCookieMaxAge = 31_536_000

function isMode(value: string): value is Mode {
  return value === 'light' || value === 'dark'
}

function isPalette(value: string): value is Palette {
  return Object.hasOwn(palettes, value)
}

function parseTheme(value: string | null | undefined): Theme | undefined {
  const [mode = '', palette = 'green'] = value?.split('-') ?? []
  if (isMode(mode) && isPalette(palette)) return { mode, palette }
}

function readThemeCookie() {
  const prefix = `${themeCookieName}=`
  return document.cookie
    .split(';')
    .map((cookie) => cookie.trim())
    .find((cookie) => cookie.startsWith(prefix))
    ?.slice(prefix.length)
}

function readTheme(): Theme {
  try {
    const savedTheme = parseTheme(readThemeCookie())
    if (savedTheme) return savedTheme
  } catch {
    // Cookie access can be blocked by browser settings.
  }

  try {
    const previousTheme = parseTheme(window.localStorage.getItem(themeCookieName))
    if (previousTheme) return previousTheme
  } catch {
    // The theme can still be selected when storage is unavailable.
  }
  return {
    mode: window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light',
    palette: 'green',
  }
}

export default function Navbar() {
  const [theme, setTheme] = useState<Theme>(readTheme)

  useEffect(() => {
    document.documentElement.dataset.theme = theme.mode
    document.documentElement.dataset.palette = theme.palette

    try {
      const secure = window.location.protocol === 'https:' ? '; Secure' : ''
      const savedTheme = `${theme.mode}-${theme.palette}`
      document.cookie =
        `${themeCookieName}=${savedTheme}; Path=/; Max-Age=${themeCookieMaxAge}; SameSite=Lax${secure}`
      if (readThemeCookie() === savedTheme) {
        window.localStorage.removeItem(themeCookieName)
      }
    } catch {
      // The selected theme remains active for this visit.
    }

  }, [theme])

  return (
    <nav className="navbar" aria-label="Main navigation">
      <NavLink to="/" end>Today</NavLink>
      <NavLink to="/habits">Habits</NavLink>
      <NavLink to="/history">History</NavLink>
      <div className="navbar__theme-controls">
        <label className="navbar__theme">
          Mode
          <select
            value={theme.mode}
            onChange={(event) => {
              const mode = event.currentTarget.value
              if (isMode(mode)) setTheme((current) => ({ ...current, mode }))
            }}
          >
            <option value="light">Light</option>
            <option value="dark">Dark</option>
          </select>
        </label>
        <label className="navbar__theme">
          Palette
          <select
            value={theme.palette}
            onChange={(event) => {
              const palette = event.currentTarget.value
              if (isPalette(palette)) setTheme((current) => ({ ...current, palette }))
            }}
          >
            {Object.entries(palettes).map(([value, label]) => (
              <option key={value} value={value}>{label}</option>
            ))}
          </select>
        </label>
      </div>
    </nav>
  )
}
