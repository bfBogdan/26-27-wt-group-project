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

async function checkMutationResponse(response: Response, action: string) {
  if (response.ok) return

  const body: unknown = await response.json().catch(() => null)
  if (body && typeof body === 'object' && 'message' in body &&
      typeof body.message === 'string' && body.message.trim()) {
    throw new Error(body.message)
  }

  throw new Error(`Could not ${action} the habit (HTTP ${response.status}).`)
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

  await checkMutationResponse(response, id === undefined ? 'add' : 'save')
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
  await checkMutationResponse(response, 'delete')
}
