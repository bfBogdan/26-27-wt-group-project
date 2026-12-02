import { useEffect, useRef, useState } from 'react'
import { advanceHabit, resetHabitProgress } from '../api/habits'
import type { Habit } from '../components/HabitCard'
import HabitList from '../components/HabitList'
import { useHabits } from '../hooks/useHabits'
import './HomePage.css'

type HabitFilter = 'all' | 'complete' | 'incomplete'
type ProgressAction = 'add' | 'complete' | 'reset'

function canAddStep(habit: Habit) {
  return habit.dailyTarget - habit.completedAmount > 1
}

export default function HomePage() {
  const { habits, error, setHabits } = useHabits()
  const [filter, setFilter] = useState<HabitFilter>('all')
  const [pending, setPending] = useState<number[]>([])
  const [progressError, setProgressError] = useState('')
  const [progressNotice, setProgressNotice] = useState('')
  const requests = useRef(new Map<number, AbortController>())
  const filterInput = useRef<HTMLSelectElement>(null)

  useEffect(() => {
    const active = requests.current
    return () => active.forEach((request) => request.abort())
  }, [])

  const visibleHabits = habits?.filter(
    (habit) => filter === 'all' || habit.completed === (filter === 'complete'),
  ) ?? []
  const completed = habits?.filter((habit) => habit.completed).length ?? 0
  const total = habits?.length ?? 0

  async function changeProgress(habit: Habit, action: ProgressAction) {
    const unavailable = action === 'reset'
      ? habit.completedAmount === 0
      : habit.completed || (action === 'add' && !canAddStep(habit))
    if (unavailable || requests.current.has(habit.id)) return

    const controller = new AbortController()
    requests.current.set(habit.id, controller)
    setPending((current) => [...current, habit.id])
    setProgressError('')
    setProgressNotice('')
    try {
      const updated = await (action === 'reset'
        ? resetHabitProgress(habit, controller.signal)
        : advanceHabit(habit, action === 'complete', controller.signal))
      if (controller.signal.aborted) return

      const focusedButton = document.activeElement
      if (focusedButton?.getAttribute('data-progress-habit') === String(habit.id)) {
        if (updated.completed || (action === 'reset' && filterInput.current?.value === 'complete')) {
          filterInput.current?.focus()
        } else if (action === 'add' && !canAddStep(updated)) {
          focusedButton.parentElement?.querySelector<HTMLButtonElement>('[data-complete-progress]')?.focus()
        }
      }
      setHabits((current) => current?.map((item) => item.id === updated.id ? updated : item) ?? null)
      const notice = action === 'reset' ? `Progress reset for ${updated.name}.`
        : updated.completed ? `${updated.name} is complete for today.`
          : `${updated.name}, ${updated.completedAmount} of ${updated.dailyTarget} complete.`
      setProgressNotice(notice)
    } catch (error) {
      if (controller.signal.aborted) return
      setProgressError(error instanceof Error ? error.message : 'Could not update progress.')
    } finally {
      requests.current.delete(habit.id)
      if (!controller.signal.aborted) setPending((current) => current.filter((id) => id !== habit.id))
    }
  }

  return (
    <main className="today-page">
      <header className="today-page__header">
        <h1>Today</h1>
        {total > 0 && (
          <p>{completed} of {total} habits complete ({Math.round(completed / total * 100)}%)</p>
        )}
      </header>

      {error && <p role="alert">{error}</p>}
      {progressError && <p role="alert">{progressError}</p>}
      {!error && habits === null && <p role="status">Loading habits…</p>}
      {habits?.length === 0 && <p>No habits yet.</p>}

      {total > 0 && (
        <label className="today-page__filter">
          Daily completion
          <select
            ref={filterInput}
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

      <p className="today-page__filter-results" role="status">{progressNotice}</p>
      {visibleHabits.length > 0 && (
        <HabitList
          habits={visibleHabits}
          renderActions={(habit) => {
            const unavailable = pending.includes(habit.id)
            return (
              <>
                <button
                  type="button"
                  aria-label={`Reset progress for ${habit.name}`}
                  aria-disabled={unavailable || habit.completedAmount === 0}
                  data-progress-habit={habit.id}
                  onClick={() => void changeProgress(habit, 'reset')}
                >
                  Reset progress
                </button>
                {!habit.completed && (
                  <div className="today-page__advance">
                    {canAddStep(habit) && (
                      <button
                        type="button"
                        aria-label={`Add 1 to ${habit.name}`}
                        aria-disabled={unavailable}
                        data-progress-habit={habit.id}
                        onClick={() => void changeProgress(habit, 'add')}
                      >
                        Add 1
                      </button>
                    )}
                    <button
                      type="button"
                      aria-label={`Mark ${habit.name} complete`}
                      aria-disabled={unavailable}
                      data-progress-habit={habit.id}
                      data-complete-progress
                      onClick={() => void changeProgress(habit, 'complete')}
                    >
                      Mark complete
                    </button>
                  </div>
                )}
              </>
            )
          }}
        />
      )}
    </main>
  )
}
