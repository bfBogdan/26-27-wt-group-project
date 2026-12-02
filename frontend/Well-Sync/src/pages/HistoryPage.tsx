import { useEffect, useRef, useState } from 'react'
import { fetchHabits } from '../api/habits'
import type { Habit } from '../components/HabitCard'
import HabitList from '../components/HabitList'
import './HistoryPage.css'

type HistoryResult = { date: string } & ({ habits: Habit[] } | { error: string })

const earliestDate = '0001-01-01'
const dayFormatter = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium',
  timeZone: 'UTC',
})

function localDateString() {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

export default function HistoryPage() {
  const today = localDateString()
  const [selectedDate, setSelectedDate] = useState(localDateString)
  const [result, setResult] = useState<HistoryResult | null>(null)
  const [requestAttempt, setRequestAttempt] = useState(0)
  const dateInput = useRef<HTMLInputElement>(null)
  const dateIsValid = /^\d{4}-\d{2}-\d{2}$/.test(selectedDate) &&
    selectedDate >= earliestDate && selectedDate <= today
  const canGoBack = dateIsValid && selectedDate > earliestDate
  const canGoForward = dateIsValid && selectedDate < today

  useEffect(() => {
    if (!dateIsValid) return

    const controller = new AbortController()

    async function loadHistory() {
      try {
        const habits = await fetchHabits(controller.signal, selectedDate)
        if (controller.signal.aborted) return

        setResult({
          date: selectedDate,
          habits: habits.filter((habit) => habit.createdAt.slice(0, 10) <= selectedDate),
        })
      } catch (error) {
        if (controller.signal.aborted) return
        setResult({
          date: selectedDate,
          error: error instanceof Error ? error.message : 'Could not load habit history.',
        })
      }
    }

    void loadHistory()
    return () => controller.abort()
  }, [dateIsValid, requestAttempt, selectedDate])

  const currentResult = result?.date === selectedDate ? result : null
  const habits = currentResult && 'habits' in currentResult ? currentResult.habits : null
  const error = currentResult && 'error' in currentResult ? currentResult.error : null
  const completed = habits?.filter((habit) => habit.completed).length ?? 0
  const total = habits?.length ?? 0
  const selectedDay = dateIsValid ? dayFormatter.format(new Date(`${selectedDate}T00:00:00Z`)) : ''

  function chooseDate(date: string) {
    if (date === selectedDate) return
    setSelectedDate(date)
    setResult(null)
  }

  function moveDay(direction: -1 | 1) {
    if (direction === -1 ? !canGoBack : !canGoForward) return

    // UTC arithmetic keeps calendar dates consistent across daylight saving changes.
    const date = new Date(`${selectedDate}T00:00:00Z`)
    date.setUTCDate(date.getUTCDate() + direction)
    chooseDate(date.toISOString().slice(0, 10))
  }

  return (
    <main className="history-page">
      <header className="history-page__header">
        <h1>History</h1>
        <p>Past progress is shown for your current habits and targets.</p>
      </header>

      <div className="history-page__controls">
        <div className="history-page__date-navigation">
          <label className="history-page__date">
            Date
            <input
              ref={dateInput}
              type="date"
              value={selectedDate}
              min={earliestDate}
              max={today}
              aria-invalid={Boolean(selectedDate) && !dateIsValid}
              aria-describedby={selectedDate && !dateIsValid ? 'history-date-error' : undefined}
              onChange={(event) => chooseDate(event.currentTarget.value)}
            />
          </label>
          <div className="history-page__day-buttons">
            <button type="button" aria-disabled={!canGoBack} onClick={() => moveDay(-1)}>
              Previous day
            </button>
            <button type="button" aria-disabled={!canGoForward} onClick={() => moveDay(1)}>
              Next day
            </button>
          </div>
        </div>

        <p className="history-page__summary" role="status">
          {!selectedDate && 'Choose a date to view progress.'}
          {dateIsValid && currentResult === null && `Loading history for ${selectedDay}…`}
          {habits && total === 0 && `No habits for ${selectedDay}.`}
          {total > 0 && `${selectedDay} · ${completed} of ${total} habits complete (${Math.round(completed / total * 100)}%)`}
        </p>
      </div>

      {selectedDate && !dateIsValid && (
        <p id="history-date-error" role="alert">Choose a valid date up to and including today.</p>
      )}

      {error && (
        <div className="history-page__error">
          <p role="alert">{error}</p>
          <button
            type="button"
            onClick={() => {
              dateInput.current?.focus()
              setResult(null)
              setRequestAttempt((attempt) => attempt + 1)
            }}
          >
            Try again
          </button>
        </div>
      )}

      {habits && total > 0 && <HabitList habits={habits} />}
    </main>
  )
}
