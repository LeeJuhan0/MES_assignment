import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import type { LotStatus } from '../api/types'
import { ApiError } from '../api/types'

export function Button({ variant = 'primary', size, block, ...rest }: React.ButtonHTMLAttributes<HTMLButtonElement> & { variant?: 'primary' | 'secondary' | 'tertiary' | 'danger'; size?: 'sm'; block?: boolean }) {
  return <button type="button" {...rest} className={['btn', variant, size, block ? 'block' : ''].filter(Boolean).join(' ')} />
}

const statusLabel: Record<LotStatus, [string, string]> = {
  WAITING: ['대기', 'waiting'],
  IN_PROGRESS: ['진행 중', 'progress'],
  HOLD: ['보류', 'hold'],
  COMPLETED: ['완료', 'done'],
  CANCELLED: ['취소', 'scrap'],
  SCRAPPED: ['폐기', 'scrap'],
}
export function StatusBadge({ status }: { status: LotStatus }) {
  const [text, cls] = statusLabel[status]
  return <span className={`badge ${cls}`}>{text}</span>
}
export function Badge({ tone, children }: { tone: 'waiting' | 'progress' | 'hold' | 'done' | 'scrap'; children: ReactNode }) {
  return <span className={`badge ${tone}`}>{children}</span>
}
export function Chip({ tone, children }: { tone?: 'red' | 'blue' | 'orange'; children: ReactNode }) {
  return <span className={`chip ${tone ?? ''}`}>{children}</span>
}
export function MockTag({ connected }: { connected: boolean }) {
  if (connected) return null
  return <span className="mock-tag">예시 데이터</span>
}

export function PageHead({ title, desc, connected, children }: { title: string; desc: string; connected: boolean; children?: ReactNode }) {
  return (
    <div className="page-head">
      <div>
        <h1 className="page-title">{title}<MockTag connected={connected} /></h1>
        <p className="page-desc">{desc}</p>
      </div>
      <div className="row">{children}</div>
    </div>
  )
}

export function Card({ title, right, flat, children }: { title?: string; right?: ReactNode; flat?: boolean; children: ReactNode }) {
  return (
    <section className={`card ${flat ? 'flat' : ''}`}>
      {(title || right) && (
        <div className="card-head">
          <h2 className="card-title">{title}</h2>
          {right}
        </div>
      )}
      {children}
    </section>
  )
}

export function Field({ label, help, error, children }: { label: string; help?: string; error?: string; children: ReactNode }) {
  return (
    <label className="field">
      <span>{label}</span>
      {children}
      {error ? <small className="help error">{error}</small> : help ? <small className="help">{help}</small> : null}
    </label>
  )
}

export function Segmented<T extends string>({ value, options, onChange }: { value: T; options: { value: T; label: string }[]; onChange: (v: T) => void }) {
  return (
    <div className="seg">
      {options.map((o) => (
        <button key={o.value} type="button" className={o.value === value ? 'on' : ''} onClick={() => onChange(o.value)}>{o.label}</button>
      ))}
    </div>
  )
}

export function Tabs<T extends string | number>({ value, options, onChange }: { value: T; options: { value: T; label: string; count?: number }[]; onChange: (v: T) => void }) {
  return (
    <div className="tabs">
      {options.map((o) => (
        <button key={o.value} type="button" className={o.value === value ? 'on' : ''} onClick={() => onChange(o.value)}>
          {o.label}
          {o.count ? <span className="count">{o.count}</span> : null}
        </button>
      ))}
    </div>
  )
}

export function Modal({ title, onClose, children }: { title: string; onClose: () => void; children: ReactNode }) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose()
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [onClose])
  return (
    <div className="modal-backdrop" onMouseDown={onClose}>
      <div className="modal" role="dialog" aria-modal="true" aria-label={title} onMouseDown={(e) => e.stopPropagation()}>
        <h2>{title}</h2>
        {children}
      </div>
    </div>
  )
}

export function ScoreBar({ value }: { value: number }) {
  return (
    <div className="bar-track">
      <div className="bar-fill" style={{ width: `${Math.max(0, Math.min(100, value))}%` }} />
    </div>
  )
}

interface ToastItem { id: number; title: string; body?: string; danger?: boolean }
const ToastContext = createContext<(title: string, body?: string, danger?: boolean) => void>(() => {})
export const useToast = () => useContext(ToastContext)
export function ToastProvider({ children }: { children: ReactNode }) {
  const [items, setItems] = useState<ToastItem[]>([])
  const push = useCallback((title: string, body?: string, danger?: boolean) => {
    const id = Date.now() + Math.random()
    setItems((prev) => [...prev, { id, title, body, danger }])
    setTimeout(() => setItems((prev) => prev.filter((t) => t.id !== id)), 3200)
  }, [])
  return (
    <ToastContext.Provider value={push}>
      {children}
      <div className="toast-wrap" role="status">
        {items.map((t) => (
          <div key={t.id} className={`toast ${t.danger ? 'danger' : ''}`}>
            {t.title}
            {t.body && <small>{t.body}</small>}
          </div>
        ))}
      </div>
    </ToastContext.Provider>
  )
}

export function errorMessage(e: unknown) {
  if (e instanceof ApiError) return e.message
  return '요청을 처리하지 못했습니다.'
}

export const workers = ['작업자 1', '작업자 2', '반장 1', '생산관리 1']
const WorkerContext = createContext<{ worker: string; setWorker: (w: string) => void }>({ worker: workers[0], setWorker: () => {} })
export const useWorker = () => useContext(WorkerContext)
export function WorkerProvider({ children }: { children: ReactNode }) {
  const [worker, setWorker] = useState(workers[0])
  return <WorkerContext.Provider value={{ worker, setWorker }}>{children}</WorkerContext.Provider>
}

export function useLoad<T>(loader: () => Promise<T>, deps: unknown[] = []) {
  const [data, setData] = useState<T | null>(null)
  const reload = useCallback(() => {
    loader().then(setData)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps)
  useEffect(() => {
    reload()
  }, [reload])
  return [data, reload] as const
}

export const fmt = (n: number) => n.toLocaleString('ko-KR')
export function fmtTime(iso: string) {
  const d = new Date(iso)
  const p = (n: number) => String(n).padStart(2, '0')
  return `${p(d.getMonth() + 1)}.${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}:${p(d.getSeconds())}`
}
export function fmtAgo(iso: string) {
  const min = Math.max(0, Math.round((Date.now() - new Date(iso).getTime()) / 60000))
  if (min < 1) return '방금'
  if (min < 60) return `${min}분 전`
  if (min < 1440) return `${Math.round(min / 60)}시간 전`
  return `${Math.round(min / 1440)}일 전`
}
