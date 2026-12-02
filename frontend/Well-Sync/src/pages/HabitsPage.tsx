import { useEffect, useState } from 'react'
import HabitCard, { type Habit } from '../components/HabitCard'
import './HabitsPage.css'

const userId = '00000000-0000-4000-8000-000000000003'

export default function HabitsPage() {
  const [habits, setHabits] = useState<Habit[] | null>(null)
  const [error, setError] = useState<string | null>(null)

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

  return (
    <main className="habits-page">
      <header className="habits-page__header">
        <h1>My Habits</h1>
        {habits && (
          <p>{habits.length} {habits.length === 1 ? 'habit' : 'habits'}</p>
        )}
      </header>

      {error && <p role="alert">{error}</p>}
      {!error && habits === null && <p role="status">Loading habits…</p>}
      {habits?.length === 0 && <p>No habits yet.</p>}

      {habits && habits.length > 0 && (
        <ul className="habit-list">
          {habits.map((habit) => (
            <li key={habit.id}>
              <HabitCard habit={habit} />
            </li>
          ))}
        </ul>
      )}
    </main>
  )
}