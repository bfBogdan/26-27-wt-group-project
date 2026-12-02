import type { ReactNode } from 'react'
import HabitCard, { type Habit } from './HabitCard'
import './HabitList.css'

type HabitListProps = {
  habits: Habit[]
  showProgress?: boolean
  getCategoryName?: (categoryId: Habit['categoryId']) => string
  renderActions?: (habit: Habit) => ReactNode
  onEdit?: (habit: Habit, trigger: HTMLButtonElement) => void
  onDelete?: (habit: Habit, trigger: HTMLButtonElement) => void
}

export default function HabitList({
  habits,
  showProgress = true,
  getCategoryName,
  renderActions,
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
            actions={renderActions?.(habit)}
            onEdit={onEdit}
            onDelete={onDelete}
          />
        </li>
      ))}
    </ul>
  )
}
