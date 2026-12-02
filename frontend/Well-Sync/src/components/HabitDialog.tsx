import { useLayoutEffect, useRef, useState, type FormEvent } from 'react'
import { createHabit, deleteHabit, updateHabit, type HabitCategory, type HabitInput } from '../api/habits'
import type { Habit } from './HabitCard'

export type HabitAction =
  | { kind: 'add' }
  | { kind: 'edit' | 'delete'; habit: Habit }

type HabitChange = { habit: Habit } | { deletedId: number }
type FieldErrors = Partial<Record<'name' | 'dailyTarget', string>>

type HabitDialogProps = {
  action: HabitAction
  categories: HabitCategory[] | null
  categoryError: string
  onDismiss: () => void
  onSuccess: (change: HabitChange) => void
}

export default function HabitDialog({
  action,
  categories,
  categoryError,
  onDismiss,
  onSuccess,
}: HabitDialogProps) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const nameInput = useRef<HTMLInputElement>(null)
  const targetInput = useRef<HTMLInputElement>(null)
  const cancelButton = useRef<HTMLButtonElement>(null)
  const pendingRequest = useRef<AbortController | null>(null)
  const [pending, setPending] = useState(false)
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [serverError, setServerError] = useState('')
  const [categoryId, setCategoryId] = useState(action.kind === 'edit' ? action.habit.categoryId : null)

  const isDeleting = action.kind === 'delete'
  const title = action.kind === 'add' ? 'Add habit' : isDeleting ? 'Delete habit' : 'Edit habit'
  const submitLabel = action.kind === 'edit' ? 'Save changes' : title
  const missingCategory = categoryId !== null && !categories?.some((category) => category.id === categoryId)
  const categoryHint = categoryError || (categories === null
    ? 'Loading categories…'
    : categories.length === 0 ? 'No categories are available.' : '')

  useLayoutEffect(() => {
    const dialog = dialogRef.current
    if (!dialog) return

    dialog.showModal()
    const firstControl = nameInput.current ?? cancelButton.current
    firstControl?.focus()

    return () => {
      pendingRequest.current?.abort()
      dialog.close()
    }
  }, [])

  function dismiss() {
    if (pendingRequest.current) return
    dialogRef.current?.close()
    onDismiss()
  }

  async function saveChange(write: (signal: AbortSignal) => Promise<HabitChange>) {
    const request = new AbortController()
    pendingRequest.current = request
    setPending(true)

    try {
      const change = await write(request.signal)
      if (!request.signal.aborted) {
        dialogRef.current?.close()
        onSuccess(change)
      }
    } catch (error) {
      if (!request.signal.aborted) {
        setServerError(error instanceof Error ? error.message : 'Something went wrong. Try again.')
      }
    } finally {
      pendingRequest.current = null
      if (!request.signal.aborted) setPending(false)
    }
  }

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (pendingRequest.current) return
    setServerError('')

    if (action.kind === 'delete') {
      const deletedId = action.habit.id
      void saveChange(async (signal) => {
        await deleteHabit(deletedId, signal)
        return { deletedId }
      })
      return
    }

    const name = nameInput.current?.value.trim() ?? ''
    const dailyTarget = targetInput.current?.valueAsNumber ?? NaN
    const errors: FieldErrors = {}
    if (name.length === 0 || name.length > 60) {
      errors.name = 'Enter a habit name of 1–60 characters.'
    }
    if (!Number.isInteger(dailyTarget) || dailyTarget < 1 || dailyTarget > 1000) {
      errors.dailyTarget = 'Enter a whole number from 1 to 1000.'
    }
    setFieldErrors(errors)
    if (errors.name || errors.dailyTarget) {
      const invalidField = errors.name ? nameInput.current : targetInput.current
      invalidField?.focus()
      return
    }

    if (action.kind === 'add') {
      void saveChange(async (signal) => ({
        habit: await createHabit({ name, dailyTarget, categoryId }, signal),
      }))
      return
    }

    const original = action.habit
    const changes: Partial<HabitInput> = {}
    if (name !== original.name) changes.name = name
    if (dailyTarget !== original.dailyTarget) changes.dailyTarget = dailyTarget
    if (categoryId !== original.categoryId) changes.categoryId = categoryId
    if (Object.keys(changes).length) {
      void saveChange(async (signal) => ({ habit: await updateHabit(original.id, changes, signal) }))
    } else {
      dismiss()
    }
  }

  return (
    <dialog
      ref={dialogRef}
      className="habit-dialog"
      aria-labelledby="habit-dialog-title"
      aria-describedby={isDeleting ? 'habit-dialog-description' : undefined}
      onCancel={(event) => {
        event.preventDefault()
        dismiss()
      }}
    >
      <h2 id="habit-dialog-title">{title}</h2>
      <form className="habit-dialog__form" noValidate onSubmit={submit}>
        {action.kind === 'delete' ? (
          <p id="habit-dialog-description">
            Delete <strong>{action.habit.name}</strong>? This also removes its progress history.
          </p>
        ) : (
          <>
            <div className="habit-dialog__field">
              <label htmlFor="habit-name">Name</label>
              <input
                ref={nameInput}
                id="habit-name"
                required
                maxLength={60}
                defaultValue={action.kind === 'edit' ? action.habit.name : ''}
                readOnly={pending}
                aria-invalid={Boolean(fieldErrors.name)}
                aria-describedby={fieldErrors.name ? 'habit-name-error' : undefined}
              />
              {fieldErrors.name && <p id="habit-name-error" role="alert">{fieldErrors.name}</p>}
            </div>
            <div className="habit-dialog__field">
              <label htmlFor="habit-daily-target">Daily target</label>
              <input
                ref={targetInput}
                id="habit-daily-target"
                type="number"
                required
                min={1}
                max={1000}
                step={1}
                defaultValue={action.kind === 'edit' ? action.habit.dailyTarget : 1}
                readOnly={pending}
                aria-invalid={Boolean(fieldErrors.dailyTarget)}
                aria-describedby={fieldErrors.dailyTarget ? 'habit-target-error' : undefined}
              />
              {fieldErrors.dailyTarget && <p id="habit-target-error" role="alert">{fieldErrors.dailyTarget}</p>}
            </div>
            <div className="habit-dialog__field">
              <label htmlFor="habit-category">Category</label>
              <select
                id="habit-category"
                value={categoryId ?? ''}
                disabled={pending || categories === null}
                aria-describedby={categoryHint ? 'habit-category-hint' : undefined}
                onChange={(event) => {
                  const value = event.currentTarget.value
                  setCategoryId(value ? Number(value) : null)
                }}
              >
                <option value="">Uncategorized</option>
                {missingCategory && <option value={categoryId} disabled>Current category unavailable</option>}
                {categories?.map((category) => (
                  <option key={category.id} value={category.id}>{category.name}</option>
                ))}
              </select>
              {categoryHint && <p id="habit-category-hint">{categoryHint}</p>}
            </div>
          </>
        )}

        {serverError && <p role="alert">{serverError}</p>}
        {pending && <p role="status">{isDeleting ? 'Deleting habit…' : 'Saving habit…'}</p>}

        <div className="habits-page__actions">
          <button
            ref={cancelButton}
            className="habits-button"
            type="button"
            aria-disabled={pending}
            onClick={dismiss}
          >
            Cancel
          </button>
          <button
            className={isDeleting ? 'habits-button' : 'habits-button habits-button--primary'}
            type="submit"
            aria-disabled={pending}
          >
            {submitLabel}
          </button>
        </div>
      </form>
    </dialog>
  )
}
