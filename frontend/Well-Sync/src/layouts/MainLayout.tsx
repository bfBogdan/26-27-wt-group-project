import { Outlet } from 'react-router'
import Navbar from '../components/Navbar'
import { useTheme } from '../hooks/useTheme'
import '../styles/themes.css'

export default function MainLayout() {
  const appearance = useTheme()

  return (
    <>
      <Navbar />
      <Outlet context={appearance} />
    </>
  )
}
