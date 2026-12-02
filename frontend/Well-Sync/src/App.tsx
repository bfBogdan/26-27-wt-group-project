import { Routes, Route } from 'react-router'
import MainLayout from './layouts/MainLayout'
import HomePage from './pages/HomePage'
import HabitsPage from './pages/HabitsPage'
import HistoryPage from './pages/HistoryPage'
import MorePage from './pages/MorePage'

function App() {
  return (
    <Routes>
      <Route element={<MainLayout />}>
        <Route index element={<HomePage />} />
        <Route path="habits" element={<HabitsPage />} />
        <Route path="history" element={<HistoryPage />} />
        <Route path="more" element={<MorePage />} />
        <Route path="*" element={<h1>404 - Not Found</h1>} />
      </Route>
    </Routes>
  )
}

export default App
