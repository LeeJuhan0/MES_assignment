import type { Dashboard, EquipmentStatus, Notification, Report } from '../api/types'
import { equipments, processes } from './store'

function seeded(seed: number) {
  let s = seed
  return () => {
    s = (s * 9301 + 49297) % 233280
    return s / 233280
  }
}
function walk(n: number, start: number, drift: number, vol: number, seed: number) {
  const r = seeded(seed)
  const out: number[] = []
  let v = start
  for (let i = 0; i < n; i++) {
    v += drift + (r() - 0.5) * vol
    out.push(Math.round(v * 10) / 10)
  }
  return out
}
const ago = (min: number) => new Date(Date.now() - min * 60000).toISOString()

const telemetry: Record<number, { t: number[]; p: number[]; count: number }> = {}
equipments.forEach((e) => {
  telemetry[e.id] = { t: walk(60, e.processId === 1 ? 78 : 42, 0, 1.2, e.id * 7), p: walk(60, e.processId === 1 ? 118 : 60, 0, 2, e.id * 13), count: 120 + e.id * 37 }
})

export function equipmentStatuses(): EquipmentStatus[] {
  return equipments.map((e) => {
    const tel = telemetry[e.id]
    const stopped = e.id === 3
    const idle = e.id === 6
    if (!stopped && !idle) {
      const lastT = tel.t[tel.t.length - 1]
      const lastP = tel.p[tel.p.length - 1]
      const baseT = e.processId === 1 ? 78 : 42
      const baseP = e.processId === 1 ? 118 : 60
      tel.t = [...tel.t.slice(1), Math.round((lastT + (baseT - lastT) * 0.1 + (Math.random() - 0.5) * 1.4) * 10) / 10]
      tel.p = [...tel.p.slice(1), Math.round((lastP + (baseP - lastP) * 0.1 + (Math.random() - 0.5) * 2.2) * 10) / 10]
      tel.count += Math.random() < 0.6 ? 1 : 0
    }
    return {
      id: e.id,
      name: e.name,
      processName: processes.find((p) => p.id === e.processId)!.name,
      state: stopped ? 'STOPPED' : idle ? 'IDLE' : 'RUNNING',
      stopReason: stopped ? '금형 온도 이상' : null,
      lotNumber: stopped || idle ? null : `LOT-EX-00${e.id}`,
      temperature: stopped ? tel.t.map((v, i) => (i > 44 ? v + (i - 44) * 0.9 : v)) : tel.t,
      pressure: tel.p,
      count: tel.count,
      lastReceivedAt: stopped ? ago(12) : new Date().toISOString(),
    }
  })
}

let notifications: Notification[] = [
  { id: 1, kind: 'EQUIPMENT_STOPPED', source: '사출 3호기', title: '금형 온도 이상으로 정지했어요', body: '금형 온도가 기준값 85도를 넘어 자동으로 정지했습니다. 진행 중이던 LOT은 보류 상태로 바뀌었습니다.', occurredAt: ago(12), read: false },
  { id: 2, kind: 'TELEMETRY_OUT_OF_RANGE', source: '사출 2호기', title: '압력이 기준 범위를 벗어났어요', body: '사출 압력 131bar, 기준 범위는 105~128bar 입니다.', occurredAt: ago(27), read: false },
  { id: 3, kind: 'LOW_STOCK', source: '재고', title: '금속 단자가 안전재고 아래로 내려갔어요', body: '현재고 540개, 안전재고 600개입니다.', occurredAt: ago(41), read: false },
  { id: 4, kind: 'WORK_DONE', source: '조립 1라인', title: '조립 작업을 마쳤어요', body: '양품 480개, 불량 20개로 완료했습니다. 다음 공정인 검사 대기 목록에 올라갔습니다.', occurredAt: ago(58), read: true },
  { id: 5, kind: 'BATCH_FAILED', source: '실적 집계', title: '어제 실적 집계가 실패했어요', body: '집계 배치가 3회 재시도 후 실패했습니다. 리포트의 어제 수치가 비어 있습니다.', occurredAt: ago(540), read: true },
]
export const listNotifications = () => notifications
export function markRead(id: number) {
  notifications = notifications.map((n) => (n.id === id ? { ...n, read: true } : n))
}
export function markAllRead() {
  notifications = notifications.map((n) => ({ ...n, read: true }))
}

export function dashboard(): Dashboard {
  return {
    todayGood: 1240,
    todayDelta: 94,
    todaySeries: walk(40, 20, 0.55, 1.6, 3),
    defectRate: 2.8,
    defectDelta: -0.4,
    defectSeries: walk(40, 40, -0.4, 1.4, 5),
    utilization: [
      { name: '사출 가동률', value: 92.4, delta: 1.2, series: walk(30, 10, 0.3, 1.5, 11) },
      { name: '조립 가동률', value: 88.1, delta: -2.6, series: walk(30, 20, -0.3, 1.5, 17) },
      { name: '검사 대기 LOT', value: 14, delta: -3, series: walk(30, 20, -0.2, 1.5, 23) },
    ],
    scores: [
      { name: '사출 1호기', score: 72 },
      { name: '사출 2호기', score: 57 },
      { name: '조립 1라인', score: 91 },
    ],
    hourly: [62, 88, 104, 97, 40, 110, 121, 115, 96, 78].map((value, i) => ({ label: `${i + 8}시`, value })),
  }
}

export function report(period: Report['period']): Report {
  const n = period === 'DAY' ? 7 : period === 'WEEK' ? 6 : 6
  const r = seeded(period.length * 31)
  const results = Array.from({ length: n }, (_, i) => {
    const scale = period === 'DAY' ? 1 : period === 'WEEK' ? 5 : 21
    const input = Math.round((1100 + r() * 300) * scale)
    const defect = Math.round(input * (0.02 + r() * 0.025))
    const d = new Date()
    if (period === 'DAY') d.setDate(d.getDate() - (n - 1 - i))
    if (period === 'WEEK') d.setDate(d.getDate() - (n - 1 - i) * 7)
    if (period === 'MONTH') d.setMonth(d.getMonth() - (n - 1 - i))
    const date = period === 'MONTH' ? `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}` : `${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}${period === 'WEEK' ? ' 주' : ''}`
    return { date, input, good: input - defect, defect, yieldRate: Math.round(((input - defect) / input) * 1000) / 10 }
  })
  const total = results.reduce((s, x) => s + x.defect, 0)
  const defects = [
    { type: '미성형', count: Math.round(total * 0.42) },
    { type: '버', count: Math.round(total * 0.24) },
    { type: '치수 불량', count: Math.round(total * 0.2) },
    { type: '긁힘', count: Math.round(total * 0.14) },
  ]
  return { period, results, defects, hourly: dashboard().hourly }
}
