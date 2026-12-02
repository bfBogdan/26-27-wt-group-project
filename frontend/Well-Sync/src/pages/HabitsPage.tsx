import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import { fetchHabitCategories, type HabitCategory } from '../api/habits'
import type { Habit } from '../components/HabitCard'
import HabitDialog, { type HabitAction } from '../components/HabitDialog'
import HabitList from '../components/HabitList'
import { useHabits } from '../hooks/useHabits'
import './HabitsPage.css'

const dateFormatter = new Intl.DateTimeFormat('en-GB', { dateStyle: 'medium' })

export default function HabitsPage() {
  const { habits, error, setHabits } = useHabits()
  const [categories, setCategories] = useState<HabitCategory[] | null>(null)
  const [categoryError, setCategoryError] = useState('')
  const [action, setAction] = useState<HabitAction | null>(null)
  const [notice, setNotice] = useState('')
  const addButton = useRef<HTMLButtonElement>(null)
  const returnFocus = useRef<HTMLButtonElement | null>(null)

  useEffect(() => {
    const controller = new AbortController()
    void fetchHabitCategories(controller.signal).then(
      (data) => {
        if (!controller.signal.aborted) setCategories(data)
      },
      (error: unknown) => {
        if (!controller.signal.aborted) {
          setCategoryError(error instanceof Error ? error.message : 'Could not load categories.')
        }
      },
    )
    return () => controller.abort()
  }, [])

  useLayoutEffect(() => {
    if (action || !returnFocus.current) return

    const trigger = returnFocus.current
    returnFocus.current = null
    if (trigger.isConnected && trigger.getClientRects().length > 0) {
      trigger.focus()
    } else {
      addButton.current?.focus()
    }
  }, [action])

  function openDialog(nextAction: HabitAction, trigger: HTMLButtonElement) {
    returnFocus.current = trigger
    setNotice('')
    setAction(nextAction)
  }

  function editHabit(habit: Habit, trigger: HTMLButtonElement) {
    openDialog({ kind: 'edit', habit }, trigger)
  }

  function removeHabit(habit: Habit, trigger: HTMLButtonElement) {
    openDialog({ kind: 'delete', habit }, trigger)
  }

  const categoryNames = new Map<number, string>(categories?.map(({ id, name }) => [id, name]))

  function getCategoryName(categoryId: Habit['categoryId']) {
    if (categoryId === null) return 'Uncategorized'
    return categoryNames.get(categoryId) ??
      (categories === null && !categoryError ? 'Loading category…' : 'Category unavailable')
  }

  return (
    <main className="habits-page">
      <header className="habits-page__header">
        <div>
          <h1>Habits</h1>
          {habits && <p>{habits.length} {habits.length === 1 ? 'habit' : 'habits'}</p>}
        </div>
        <button
          ref={addButton}
          className="habits-button habits-button--primary"
          type="button"
          disabled={habits === null}
          onClick={(event) => openDialog({ kind: 'add' }, event.currentTarget)}
        >
          Add habit
        </button>
      </header>

      <p className="habits-page__notice" role="status">{notice}</p>
      {error && <p role="alert">{error}</p>}
      {categoryError && <p role="alert">{categoryError}</p>}
      {!error && habits === null && <p role="status">Loading habits…</p>}
      {habits?.length === 0 && <p>No habits yet.</p>}

      {habits && habits.length > 0 && (
        <>
          <div className="habits-page__cards">
            <HabitList
              habits={habits}
              showProgress={false}
              getCategoryName={getCategoryName}
              onEdit={editHabit}
              onDelete={removeHabit}
            />
          </div>
          <div className="habits-page__table">
            <table aria-label="Habit list">
              <thead>
                <tr>
                  <th scope="col">Habit</th>
                  <th scope="col">Category</th>
                  <th scope="col">Daily target</th>
                  <th scope="col">Added</th>
                  <th scope="col">Actions</th>
                </tr>
              </thead>
              <tbody>
                {habits.map((habit) => (
                  <tr key={habit.id}>
                    <th scope="row">{habit.name}</th>
                    <td>{getCategoryName(habit.categoryId)}</td>
                    <td>{habit.dailyTarget}</td>
                    <td>
                      <time dateTime={habit.createdAt}>
                        {dateFormatter.format(new Date(habit.createdAt))}
                      </time>
                    </td>
                    <td>
                      <div className="habits-page__actions">
                        <button
                          className="habits-button"
                          type="button"
                          aria-label={`Edit ${habit.name}`}
                          onClick={(event) => editHabit(habit, event.currentTarget)}
                        >
                          Edit
                        </button>
                        <button
                          className="habits-button"
                          type="button"
                          aria-label={`Delete ${habit.name}`}
                          onClick={(event) => removeHabit(habit, event.currentTarget)}
                        >
                          Delete
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
      {action && (
        <HabitDialog
          action={action}
          categories={categories}
          categoryError={categoryError}
          onDismiss={() => setAction(null)}
          onSuccess={(change) => {
            if ('deletedId' in change) {
              setHabits((current) => current?.filter((habit) => habit.id !== change.deletedId) ?? [])
              returnFocus.current = addButton.current
              setNotice('Habit deleted.')
            } else {
              const savedHabit = change.habit
              setHabits((current) => [
                ...(current ?? []).filter((habit) => habit.id !== savedHabit.id),
                savedHabit,
              ].sort((a, b) => a.name.localeCompare(b.name)))
              setNotice(action.kind === 'add' ? 'Habit added.' : 'Habit updated.')
            }
            setAction(null)
          }}
        />
      )}
    </main>
  )
}
