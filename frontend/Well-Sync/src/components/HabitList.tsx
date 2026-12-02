import HabitCard, { type Habit } from './HabitCard'
import './HabitList.css'

type HabitListProps = {
  habits: Habit[]
  showProgress?: boolean
  getCategoryName?: (categoryId: Habit['categoryId']) => string
  onEdit?: (habit: Habit, trigger: HTMLButtonElement) => void
  onDelete?: (habit: Habit, trigger: HTMLButtonElement) => void
}

export default function HabitList({
  habits,
  showProgress = true,
  getCategoryName,
  onEdit,
  onDelete,
}: HabitListProps) {
  return (
    <ul className="habit-list" role="list">
      {habits.map((habit) => (
        <li key={habit.id}>
          <HabitCard
            habit={habit}
            showProgress={showProgress}
            categoryName={getCategoryName?.(habit.categoryId)}
            onEdit={onEdit}
            onDelete={onDelete}
          />
        </li>
      ))}
    </ul>
  )
}
