import * as store from '../mocks/store'
import * as data from '../mocks/data'
import { ApiError } from './types'
import type { AssistantAnswer, Equipment, Item, Lot, LotTrace, MaterialCheck, Process, Report, Stock, StockHistory, WorkOrder } from './types'

export const connected = {
  stocks: true,
  workOrders: true,
  lots: true,
  lotHistory: true,
  equipment: false,
  notifications: false,
  dashboard: false,
  reports: false,
  assistant: false,
  auth: false,
}

function mock<T>(fn: () => T): Promise<T> {
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      try {
        resolve(fn())
      } catch (e) {
        reject(e)
      }
    }, 120)
  })
}

const REASON_LABEL: Record<string, string> = { RECEIPT: '입고', CONSUME: '공정 투입', PRODUCE: '완제품 입고' }

function describe(error: { code: string; message: string; details?: Record<string, unknown>[] }) {
  const d = error.details?.[0]
  if (error.code !== 'INSUFFICIENT_STOCK' || !d) return error.message
  return `${d.itemName} 재고가 부족합니다. 필요 ${Number(d.required).toLocaleString()}${d.unit}, 현재 ${Number(d.available).toLocaleString()}${d.unit}`
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const body = await fetch(`/api/v1${path}`, { ...init, headers: { 'Content-Type': 'application/json' } })
    .then((res) => (res.status === 204 ? { data: undefined } : res.json()))
    .catch(() => {
      throw new ApiError('NETWORK_ERROR', '서버에 연결할 수 없습니다.')
    })
  if (body.error) throw new ApiError(body.error.code, describe(body.error))
  return body.data
}
const list = <T>(path: string) => request<{ items: T[] }>(path).then((body) => body.items)

export const getItems = () => list<Item>('/items')
export const getProcesses = () => list<Process>('/processes')
export const getEquipments = () => list<Equipment>('/equipments')

export const getStocks = () => list<Stock>('/stocks')
export const getStockHistories = (itemId: number) =>
  list<StockHistory>(`/stocks/${itemId}/histories`).then((items) => items.map((h) => ({ ...h, reason: REASON_LABEL[h.reason] ?? h.reason })))
export const receiveStock = (itemId: number, quantity: number, expiresOn?: string) =>
  request<Stock>(`/stocks/${itemId}/receipts`, { method: 'POST', body: JSON.stringify({ quantity, expiresOn: expiresOn || undefined }) })

export const getWorkOrders = () => list<WorkOrder>('/work-orders')
export const checkMaterials = (itemId: number, quantity: number) => list<MaterialCheck>(`/work-orders/material-check?itemId=${itemId}&quantity=${quantity}`)
export const createWorkOrder = (itemId: number, quantity: number, dueDate: string, workerName: string) =>
  request<WorkOrder>('/work-orders', { method: 'POST', body: JSON.stringify({ itemId, quantity, dueDate, workerName }) })
export const cancelWorkOrder = (workOrderId: number, workerName: string) =>
  request<WorkOrder>(`/work-orders/${workOrderId}/cancel`, { method: 'POST', body: JSON.stringify({ workerName }) })

export const getLots = (processId: number) => list<Lot>(`/lots?processId=${processId}`)
export const getLotCounts = () =>
  list<{ processId: number; count: number }>('/lots/counts').then((items) => Object.fromEntries(items.map((c) => [c.processId, c.count])) as Record<number, number>)
export const startLot = (lotId: number, equipmentId: number, workerName: string) =>
  request<Lot>(`/lots/${lotId}/start`, { method: 'POST', body: JSON.stringify({ equipmentId, workerName }) })
export const completeLot = (lotId: number, good: number, defect: number, workerName: string, inspection?: { viscosity: number; colorDifference: number }) =>
  request<Lot>(`/lots/${lotId}/complete`, { method: 'POST', body: JSON.stringify({ goodQuantity: good, defectQuantity: defect, workerName, ...inspection }) })
export const getLotTrace = (lotNumber: string) => request<LotTrace>(`/lots/trace?lotNumber=${encodeURIComponent(lotNumber)}`)
export const getLotNumbers = () => list<string>('/lots/numbers')

export const getEquipmentStatuses = () => mock(() => data.equipmentStatuses())
export const getNotifications = () => mock(() => data.listNotifications())
export const readNotification = (id: number) => mock(() => data.markRead(id))
export const readAllNotifications = () => mock(() => data.markAllRead())
export const getDashboard = () => mock(() => data.dashboard())
export const getReport = (period: Report['period']) => mock(() => data.report(period))

export const resetDemo = () => request<void>('/demo/reset', { method: 'POST' })

export function askAssistant(question: string): Promise<AssistantAnswer> {
  return mock(() => {
    const queriedAt = new Date().toISOString()
    if (/재고|자재|남았/.test(question)) {
      const stocks = store.listStocks()
      return { text: '현재 재고는 아래와 같아요.', queriedAt, evidence: stocks.map((s) => ({ label: s.itemName, value: `${s.quantity.toLocaleString()}${s.unit}` })) }
    }
    if (/설비|멈|정지|호기/.test(question)) {
      const stopped = data.equipmentStatuses().filter((e) => e.state === 'STOPPED')
      if (stopped.length === 0) return { text: '지금 정지한 설비는 없어요.', queriedAt, evidence: [] }
      return { text: `${stopped.map((e) => e.name).join(', ')}가 정지해 있어요.`, queriedAt, evidence: stopped.map((e) => ({ label: e.name, value: e.stopReason ?? '사유 없음' })) }
    }
    if (/작업|순서|일정|지시/.test(question)) {
      const orders = store.listWorkOrders()
      if (orders.length === 0) return { text: '발행된 작업지시가 없어요.', queriedAt, evidence: [] }
      return { text: `작업지시 ${orders.length}건이 있어요.`, queriedAt, evidence: orders.map((o) => ({ label: `${o.orderNumber} ${o.itemName}`, value: `${o.progress}%` })) }
    }
    return { text: '조회할 수 있는 데이터에서 답을 찾지 못했어요. 재고, 설비 상태, 작업지시에 대해 물어봐 주세요.', queriedAt, evidence: [] }
  })
}
