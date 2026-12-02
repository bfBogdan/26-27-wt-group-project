import { useEffect, useState } from 'react'

type Mode = 'light' | 'dark'

const palettes = {
  green: 'Green',
  blue: 'Blue',
  ember: 'Ember',
  neutral: 'Neutral',
  dracula: 'Dracula',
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
  const [mode = '', storedPalette = 'green'] = value?.split('-') ?? []
  const palette = storedPalette === 'purple' ? 'green' : storedPalette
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

export function useTheme() {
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

  return {
    theme,
    palettes,
    selectMode(value: string) {
      if (isMode(value)) setTheme((current) => ({ ...current, mode: value }))
    },
    selectPalette(value: string) {
      if (isPalette(value)) setTheme((current) => ({ ...current, palette: value }))
    },
  }
}
