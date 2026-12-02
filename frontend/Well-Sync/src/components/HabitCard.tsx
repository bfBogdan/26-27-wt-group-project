import type { ReactNode } from 'react'
import './HabitCard.css'

export type Habit = {
  id: number
  categoryId: number | null
  name: string
  dailyTarget: number
  createdAt: string
  date: string
  completed: boolean
  completedAmount: number
}

type HabitCardProps = {
  habit: Habit
  categoryName?: string
  actions?: ReactNode
  showProgress?: boolean
  onEdit?: (habit: Habit, trigger: HTMLButtonElement) => void
  onDelete?: (habit: Habit, trigger: HTMLButtonElement) => void
}

const dateFormatter = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium',
})

export default function HabitCard({
  habit,
  categoryName,
  actions,
  showProgress = true,
  onEdit,
  onDelete,
}: HabitCardProps) {
  const addedDate = new Date(habit.createdAt)

  return (
    <article className="habit-card">
      <h2 className="habit-card__name">{habit.name}</h2>

      {categoryName && (
        <p className="habit-card__category">{categoryName}</p>
      )}

      <dl className="habit-card__details">
        <div>
          <dt>Daily target</dt>
          <dd>{habit.dailyTarget}</dd>
        </div>

        <div>
          <dt>Added</dt>
          <dd>
            <time dateTime={habit.createdAt}>
              {dateFormatter.format(addedDate)}
            </time>
          </dd>
        </div>

        {showProgress && (
          <div className="habit-card__progress">
            <dt>Progress for <time dateTime={habit.date}>{habit.date}</time></dt>
            <dd>
              <span>{habit.completedAmount} / {habit.dailyTarget}</span>
              <span
                className={habit.completed
                  ? 'habit-card__status habit-card__status--complete'
                  : 'habit-card__status'}
              >
                {habit.completed ? 'Complete' : 'Incomplete'}
              </span>
              <progress
                className="habit-card__progress-bar"
                aria-label={`Daily goal progress for ${habit.name}`}
                aria-valuetext={`${habit.completedAmount} of ${habit.dailyTarget}`}
                value={habit.completedAmount}
                max={habit.dailyTarget}
              />
            </dd>
          </div>
        )}
      </dl>

      {(actions || onEdit || onDelete) && (
        <div className="habit-card__actions">
          {actions}
          {onEdit && (
            <button type="button" onClick={(event) => onEdit(habit, event.currentTarget)}>
              Edit <span className="sr-only">{habit.name}</span>
            </button>
          )}

          {onDelete && (
            <button type="button" onClick={(event) => onDelete(habit, event.currentTarget)}>
              Delete <span className="sr-only">{habit.name}</span>
            </button>
          )}
        </div>
      )}
    </article>
  )
}
