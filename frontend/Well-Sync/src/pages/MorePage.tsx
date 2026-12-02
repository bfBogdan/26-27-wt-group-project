import { useEffect, useRef, useState, type FormEvent } from 'react'
import { useOutletContext } from 'react-router'
import { exportHistory, importHistory, type HistoryImportReport } from '../api/habits'
import type { useTheme } from '../hooks/useTheme'
import './MorePage.css'

export default function MorePage() {
  const { theme, palettes, selectMode, selectPalette } = useOutletContext<ReturnType<typeof useTheme>>()
  const [file, setFile] = useState<File | null>(null)
  const [report, setReport] = useState<HistoryImportReport | null>(null)
  const [busy, setBusy] = useState<'import' | 'export' | null>(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const activeRequest = useRef<AbortController | null>(null)

  useEffect(() => () => activeRequest.current?.abort(), [])

  async function transfer(operation: 'import' | 'export') {
    if (activeRequest.current || (operation === 'import' && !file)) return

    const request = new AbortController()
    activeRequest.current = request
    setBusy(operation)
    setError('')
    setNotice('')
    try {
      if (operation === 'import' && file) {
        setReport(null)
        const result = await importHistory(file, request.signal)
        if (request.signal.aborted) return
        setReport(result)
        setNotice(`${result.imported} imported, ${result.skipped} skipped, ${result.invalid} invalid.`)
      } else {
        const csv = await exportHistory(request.signal)
        if (request.signal.aborted) return
        const url = URL.createObjectURL(csv)
        const link = document.createElement('a')
        link.href = url
        link.download = 'wellsync-history.csv'
        document.body.append(link)
        link.click()
        link.remove()
        window.setTimeout(() => URL.revokeObjectURL(url), 1000)
        setNotice('CSV download started.')
      }
    } catch (error) {
      if (!request.signal.aborted) {
        setError(error instanceof Error ? error.message : 'The CSV operation failed.')
      }
    } finally {
      activeRequest.current = null
      if (!request.signal.aborted) setBusy(null)
    }
  }

  function submitImport(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    void transfer('import')
  }

  return (
    <main className="more-page">
      <h1>More</h1>

      <section className="more-page__panel" aria-labelledby="history-data-heading">
        <h2 id="history-data-heading">History data</h2>
        <form className="more-page__transfer" onSubmit={submitImport}>
          <div className="more-page__file">
            <label htmlFor="history-csv">CSV file</label>
            <input
              id="history-csv"
              type="file"
              accept=".csv,text/csv"
              required
              disabled={busy !== null}
              aria-describedby="csv-format"
              onChange={(event) => {
                setFile(event.currentTarget.files?.[0] ?? null)
                setReport(null)
                setError('')
                setNotice('')
              }}
            />
          </div>
          <div className="more-page__csv-actions">
            <button type="button" aria-disabled={busy !== null} onClick={() => void transfer('export')}>
              Export CSV
            </button>
            <button type="submit" aria-disabled={busy !== null}>Import CSV</button>
          </div>
        </form>
        <p id="csv-format">
          Use a UTF-8 CSV up to 1 MB with columns <code>habit_id,date,amount</code>. Dates use YYYY-MM-DD.
          Import adds logs for existing habits and skips dates that already have a log for that habit.
          Imported amounts are capped at each habit’s current target.
        </p>
        <p role="status">{busy === 'import' ? 'Importing CSV…' : busy === 'export' ? 'Preparing CSV…' : notice}</p>
        {error && <p role="alert">{error}</p>}
        {report && report.issues.length > 0 && (
          <details>
            <summary>View skipped and invalid rows</summary>
            <ul>
              {report.issues.map(({ line, message }) => <li key={line}>Row {line} · {message}</li>)}
            </ul>
          </details>
        )}
      </section>

      <section className="more-page__panel" aria-labelledby="appearance-heading">
        <h2 id="appearance-heading">Appearance</h2>
        <div className="more-page__appearance">
          <label>
            Mode
            <select value={theme.mode} onChange={(event) => selectMode(event.currentTarget.value)}>
              <option value="light">Light</option>
              <option value="dark">Dark</option>
            </select>
          </label>
          <label>
            Palette
            <select value={theme.palette} onChange={(event) => selectPalette(event.currentTarget.value)}>
              {Object.entries(palettes).map(([value, label]) => (
                <option key={value} value={value}>{label}</option>
              ))}
            </select>
          </label>
        </div>
      </section>
    </main>
  )
}
