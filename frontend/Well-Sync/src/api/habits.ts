import type { Habit } from '../components/HabitCard'

const userId = '00000000-0000-4000-8000-000000000003'

export type HabitInput = Pick<Habit, 'name' | 'dailyTarget' | 'categoryId'>
export type HabitCategory = { id: number; name: string }
type HabitWrite = Partial<HabitInput> & { clearCategory?: boolean }

function habitUrl(id?: number | 'categories', date?: string) {
  const query = new URLSearchParams({ userId })
  if (date) query.set('date', date)

  const path = id === undefined ? '/api/v1/habits' : `/api/v1/habits/${id}`
  return `${path}?${query}`
}

export async function fetchHabits(signal: AbortSignal, date?: string): Promise<Habit[]> {
  const response = await fetch(habitUrl(undefined, date), { signal })
  if (!response.ok) {
    throw new Error(`Could not load habits (HTTP ${response.status}).`)
  }

  return response.json()
}

export async function fetchHabitCategories(signal: AbortSignal): Promise<HabitCategory[]> {
  const response = await fetch(habitUrl('categories'), { signal })
  if (!response.ok) {
    throw new Error(`Could not load categories (HTTP ${response.status}).`)
  }

  return response.json()
}

async function checkResponse(response: Response, fallback: string) {
  if (response.ok) return

  const body: unknown = await response.json().catch(() => null)
  if (body && typeof body === 'object' && 'message' in body &&
      typeof body.message === 'string' && body.message.trim()) {
    throw new Error(body.message)
  }

  throw new Error(`${fallback} (HTTP ${response.status}).`)
}

async function saveHabit(
  input: HabitWrite,
  signal: AbortSignal,
  id?: number,
): Promise<Habit> {
  const response = await fetch(habitUrl(id), {
    method: id === undefined ? 'POST' : 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(input),
    signal,
  })

  await checkResponse(response, id === undefined ? 'Could not add the habit' : 'Could not save the habit')
  return response.json()
}

export function createHabit(input: HabitInput, signal: AbortSignal) {
  return saveHabit(input, signal)
}

export function updateHabit(id: number, input: Partial<HabitInput>, signal: AbortSignal) {
  const { categoryId, ...changes } = input
  const categoryChange = categoryId === null ? { clearCategory: true } : { categoryId }
  return saveHabit({ ...changes, ...categoryChange }, signal, id)
}

export async function deleteHabit(id: number, signal: AbortSignal) {
  const response = await fetch(habitUrl(id), { method: 'DELETE', signal })
  await checkResponse(response, 'Could not delete the habit')
}

export async function advanceHabit(habit: Habit, complete: boolean, signal: AbortSignal): Promise<Habit> {
  const query = new URLSearchParams({ userId, date: habit.date, complete: String(complete) })
  const response = await fetch(`/api/v1/habits/${habit.id}/logs/today?${query}`, { method: 'POST', signal })
  await checkResponse(response, 'Could not log progress')
  return response.json()
}

export async function resetHabitProgress(habit: Habit, signal: AbortSignal): Promise<Habit> {
  const query = new URLSearchParams({ userId })
  const response = await fetch(`/api/v1/habits/${habit.id}/logs/${habit.date}?${query}`, {
    method: 'DELETE',
    signal,
  })
  await checkResponse(response, 'Could not reset progress')
  return { ...habit, completedAmount: 0, completed: false }
}

export type HistoryImportReport = {
  imported: number
  skipped: number
  invalid: number
  issues: { line: number; message: string }[]
}

export async function exportHistory(signal: AbortSignal): Promise<Blob> {
  const query = new URLSearchParams({ userId })
  const response = await fetch(`/api/v1/export?${query}`, { signal })
  await checkResponse(response, 'Could not export history')
  return response.blob()
}

export async function importHistory(file: File, signal: AbortSignal): Promise<HistoryImportReport> {
  const query = new URLSearchParams({ userId })
  const body = new FormData()
  body.set('file', file)
  const response = await fetch(`/api/v1/import?${query}`, { method: 'POST', body, signal })
  await checkResponse(response, 'Could not import history')
  return response.json()
}
