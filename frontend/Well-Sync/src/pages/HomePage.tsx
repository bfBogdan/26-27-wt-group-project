import { useState } from 'react'
import HabitList from '../components/HabitList'
import { useHabits } from '../hooks/useHabits'
import './HomePage.css'

type HabitFilter = 'all' | 'complete' | 'incomplete'

export default function HomePage() {
  const { habits, error } = useHabits()
  const [filter, setFilter] = useState<HabitFilter>('all')

  const visibleHabits = habits?.filter(
    (habit) => filter === 'all' || habit.completed === (filter === 'complete'),
  ) ?? []
  const completed = habits?.filter((habit) => habit.completed).length ?? 0
  const total = habits?.length ?? 0

  return (
    <main className="today-page">
      <header className="today-page__header">
        <h1>Today</h1>
        {total > 0 && (
          <p>{completed} of {total} habits complete ({Math.round(completed / total * 100)}%)</p>
        )}
      </header>

      {error && <p role="alert">{error}</p>}
      {!error && habits === null && <p role="status">Loading habits…</p>}
      {habits?.length === 0 && <p>No habits yet.</p>}

      {total > 0 && (
        <label className="today-page__filter">
          Daily completion
          <select
            value={filter}
            onChange={(event) => {
              const value = event.currentTarget.value
              if (value === 'all' || value === 'complete' || value === 'incomplete') {
                setFilter(value)
              }
            }}
          >
            <option value="all">All habits</option>
            <option value="complete">Complete</option>
            <option value="incomplete">Incomplete</option>
          </select>
        </label>
      )}

      <p className="today-page__filter-results" role="status">
        {filter !== 'all' && (
          visibleHabits.length === 0
            ? 'No habits match this filter.'
            : `Showing ${visibleHabits.length} of ${total} habits.`
        )}
      </p>

      {visibleHabits.length > 0 && <HabitList habits={visibleHabits} />}
    </main>
  )
}
