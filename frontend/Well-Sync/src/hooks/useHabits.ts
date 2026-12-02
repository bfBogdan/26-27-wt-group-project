import { useEffect, useState } from 'react'
import { fetchHabits } from '../api/habits'
import type { Habit } from '../components/HabitCard'

export function useHabits() {
  const [habits, setHabits] = useState<Habit[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    const controller = new AbortController()

    async function loadHabits() {
      try {
        const data = await fetchHabits(controller.signal)
        if (!controller.signal.aborted) setHabits(data)
      } catch (error) {
        if (controller.signal.aborted) return
        setError(error instanceof Error ? error.message : 'Could not load habits.')
      }
    }

    void loadHabits()
    return () => controller.abort()
  }, [])

  return { habits, error, setHabits }
}
