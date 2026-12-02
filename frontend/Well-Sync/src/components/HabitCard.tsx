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
  showProgress?: boolean
  onEdit?: (habit: Habit) => void
  onDelete?: (habit: Habit) => void
}

const dateFormatter = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium',
})

export default function HabitCard({
  habit,
  categoryName,
  showProgress = false,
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
          <div>
            <dt>Progress for <time dateTime={habit.date}>{habit.date}</time></dt>
            <dd>
              {habit.completedAmount} / {habit.dailyTarget}
              {' · '}
              {habit.completed ? 'Complete' : 'Incomplete'}
            </dd>
          </div>
        )}
      </dl>

      {(onEdit || onDelete) && (
        <div className="habit-card__actions">
          {onEdit && (
            <button type="button" onClick={() => onEdit(habit)}>
              Edit <span className="sr-only">{habit.name}</span>
            </button>
          )}

          {onDelete && (
            <button type="button" onClick={() => onDelete(habit)}>
              Delete <span className="sr-only">{habit.name}</span>
            </button>
          )}
        </div>
      )}
    </article>
  )
}