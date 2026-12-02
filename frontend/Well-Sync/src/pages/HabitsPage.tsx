import { useEffect, useState } from 'react'
import HabitCard, { type Habit } from '../components/HabitCard'
import './HabitsPage.css'

const userId = '00000000-0000-4000-8000-000000000003'

type HabitFilter = 'all' | 'complete' | 'incomplete'

export default function HabitsPage() {
  const [habits, setHabits] = useState<Habit[] | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [filter, setFilter] = useState<HabitFilter>('all')

  useEffect(() => {
    const controller = new AbortController()

    async function loadHabits() {
      try {
        const query = new URLSearchParams({ userId })
        const response = await fetch(`/api/v1/habits?${query}`, {
          signal: controller.signal,
        })

        if (!response.ok) {
          throw new Error(`Could not load habits (HTTP ${response.status}).`)
        }

        const data: Habit[] = await response.json()

        if (!controller.signal.aborted) {
          setHabits(data)
        }
      } catch (error) {
        if (controller.signal.aborted) return

        setError(
          error instanceof Error ? error.message : 'Could not load habits.',
        )
      }
    }

    void loadHabits()
    return () => controller.abort()
  }, [])

  const visibleHabits = habits?.filter(
    (habit) => filter === 'all' || habit.completed === (filter === 'complete'),
  ) ?? []

  return (
    <main className="habits-page">
      <header className="habits-page__header">
        <h1>My Habits</h1>
        {habits && (
          <p role="status">
            {filter === 'all' && `${habits.length} ${habits.length === 1 ? 'habit' : 'habits'}`}
            {filter !== 'all' && `Showing ${visibleHabits.length} of ${habits.length} habits`}
          </p>
        )}
      </header>

      {error && <p role="alert">{error}</p>}
      {!error && habits === null && <p role="status">Loading habits…</p>}
      {habits?.length === 0 && <p>No habits yet.</p>}

      {habits && habits.length > 0 && (
        <label className="habits-page__filter">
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

      {habits && habits.length > 0 && visibleHabits.length === 0 && (
        <p>No habits match this filter.</p>
      )}

      {visibleHabits.length > 0 && (
        <ul className="habit-list">
          {visibleHabits.map((habit) => (
            <li key={habit.id}>
              <HabitCard habit={habit} />
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}
