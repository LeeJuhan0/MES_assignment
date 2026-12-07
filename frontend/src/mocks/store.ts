import { ApiError } from '../api/types'
import type { Equipment, Item, Lot, LotHistory, LotStatus, MaterialCheck, Process, Stock, StockHistory, WorkOrder } from '../api/types'

interface Bom { productId: number; processId: number; materialId: number; perUnit: number }
interface LotRow { id: number; lotNumber: string; workOrderId: number; itemId: number; quantity: number; processId: number | null; status: LotStatus; equipmentId: number | null; startedAt: string | null }
interface OrderRow { id: number; orderNumber: string; itemId: number; quantity: number; dueDate: string; createdAt: string }

export const items: Item[] = [
  { id: 1, code: 'RAW-RESIN', name: '플라스틱 원료', type: 'RAW', unit: 'g', lotSize: null },
  { id: 2, code: 'RAW-TERMINAL', name: '금속 단자', type: 'RAW', unit: '개', lotSize: null },
  { id: 3, code: 'FG-HOUSING-A', name: '커넥터 하우징 A', type: 'PRODUCT', unit: '개', lotSize: 500 },
  { id: 4, code: 'FG-HOUSING-B', name: '커넥터 하우징 B', type: 'PRODUCT', unit: '개', lotSize: 400 },
]
export const processes: Process[] = [
  { id: 1, code: 'INJECTION', name: '사출', sequence: 1 },
  { id: 2, code: 'ASSEMBLY', name: '조립', sequence: 2 },
  { id: 3, code: 'INSPECTION', name: '검사', sequence: 3 },
  { id: 4, code: 'PACKING', name: '포장', sequence: 4 },
]
export const equipments: Equipment[] = [
  { id: 1, name: '사출 1호기', processId: 1 },
  { id: 2, name: '사출 2호기', processId: 1 },
  { id: 3, name: '사출 3호기', processId: 1 },
  { id: 4, name: '조립 1라인', processId: 2 },
  { id: 5, name: '검사 1라인', processId: 3 },
  { id: 6, name: '포장 1라인', processId: 4 },
]
const boms: Bom[] = [
  { productId: 3, processId: 1, materialId: 1, perUnit: 10 },
  { productId: 3, processId: 2, materialId: 2, perUnit: 2 },
  { productId: 4, processId: 1, materialId: 1, perUnit: 12 },
  { productId: 4, processId: 2, materialId: 2, perUnit: 2 },
]
const safety: Record<number, number> = { 1: 3000, 2: 600, 3: 0, 4: 0 }

let stock: Record<number, number>
let ledgers: StockHistory[]
let orders: OrderRow[]
let lots: LotRow[]
let histories: LotHistory[]
let seq: number

const now = () => new Date().toISOString()
const item = (id: number) => items.find((i) => i.id === id)!
const proc = (id: number | null) => processes.find((p) => p.id === id)
const equip = (id: number | null) => equipments.find((e) => e.id === id)
const today = () => now().slice(0, 10).replace(/-/g, '')

function addLedger(itemId: number, delta: number, reason: string, lotNumber: string | null) {
  stock[itemId] += delta
  ledgers.unshift({ id: ++seq, itemId, delta, reason, lotNumber, occurredAt: now() })
}
function addHistory(lot: LotRow, action: LotHistory['action'], workerName: string, processId: number | null, good: number | null, defect: number | null) {
  histories.push({ id: ++seq, lotNumber: lot.lotNumber, processName: proc(processId)?.name ?? '완료', equipmentName: equip(lot.equipmentId)?.name ?? null, workerName, action, goodQuantity: good, defectQuantity: defect, occurredAt: now() })
}
function toLot(l: LotRow): Lot {
  const order = orders.find((o) => o.id === l.workOrderId)!
  return { id: l.id, lotNumber: l.lotNumber, workOrderNumber: order.orderNumber, itemName: item(l.itemId).name, unit: item(l.itemId).unit, quantity: l.quantity, processId: l.processId, processCode: proc(l.processId)?.code ?? null, processName: proc(l.processId)?.name ?? '완료', status: l.status, equipmentName: equip(l.equipmentId)?.name ?? null, startedAt: l.startedAt }
}

export function reset() {
  seq = 0
  stock = { 1: 10000, 2: 2000, 3: 0, 4: 0 }
  ledgers = []
  orders = []
  lots = []
  histories = []
  ledgers.push({ id: ++seq, itemId: 2, delta: 2000, reason: '입고', lotNumber: null, occurredAt: now() })
  ledgers.push({ id: ++seq, itemId: 1, delta: 10000, reason: '입고', lotNumber: null, occurredAt: now() })
}
reset()

export function listStocks(): Stock[] {
  return items.map((i) => ({ itemId: i.id, itemCode: i.code, itemName: i.name, type: i.type, unit: i.unit, quantity: stock[i.id], safetyQuantity: safety[i.id] }))
}
export function listLedgers(itemId: number): StockHistory[] {
  return ledgers.filter((l) => l.itemId === itemId)
}
export function receive(itemId: number, quantity: number) {
  if (!Number.isFinite(quantity) || quantity <= 0) throw new ApiError('INVALID_QUANTITY', '입고 수량은 1 이상이어야 합니다.')
  addLedger(itemId, quantity, '입고', null)
}
export function checkMaterials(itemId: number, quantity: number): MaterialCheck[] {
  return boms.filter((b) => b.productId === itemId).map((b) => {
    const required = b.perUnit * quantity
    const available = stock[b.materialId]
    return { itemId: b.materialId, itemName: item(b.materialId).name, unit: item(b.materialId).unit, required, available, shortage: Math.max(0, required - available) }
  })
}
export function listWorkOrders(): WorkOrder[] {
  return orders.map((o) => {
    const own = lots.filter((l) => l.workOrderId === o.id)
    const done = own.filter((l) => l.status === 'COMPLETED')
    const steps = own.reduce((sum, l) => sum + (l.status === 'COMPLETED' ? 4 : (proc(l.processId)!.sequence - 1) + (l.status === 'IN_PROGRESS' ? 0.5 : 0)), 0)
    return { id: o.id, orderNumber: o.orderNumber, itemName: item(o.itemId).name, quantity: o.quantity, dueDate: o.dueDate, createdAt: o.createdAt, lotCount: own.length, completedLotCount: done.length, goodQuantity: done.reduce((s, l) => s + l.quantity, 0), progress: own.length ? Math.round((steps / (own.length * 4)) * 100) : 0, cancelled: false }
  }).reverse()
}
export function createWorkOrder(itemId: number, quantity: number, dueDate: string, workerName: string) {
  const product = item(itemId)
  if (!product || product.type !== 'PRODUCT') throw new ApiError('ITEM_NOT_FOUND', '품목을 찾을 수 없습니다.')
  if (!Number.isInteger(quantity) || quantity <= 0) throw new ApiError('INVALID_QUANTITY', '수량은 1 이상의 정수여야 합니다.')
  if (!dueDate) throw new ApiError('INVALID_DUE_DATE', '납기를 입력해야 합니다.')
  const order: OrderRow = { id: ++seq, orderNumber: `WO-${today()}-${String(orders.length + 1).padStart(3, '0')}`, itemId, quantity, dueDate, createdAt: now() }
  orders.push(order)
  let rest = quantity
  while (rest > 0) {
    const size = Math.min(rest, product.lotSize!)
    const lot: LotRow = { id: ++seq, lotNumber: `LOT-${today()}-${String(lots.length + 1).padStart(3, '0')}`, workOrderId: order.id, itemId, quantity: size, processId: 1, status: 'WAITING', equipmentId: null, startedAt: null }
    lots.push(lot)
    addHistory(lot, 'CREATE', workerName, 1, null, null)
    rest -= size
  }
}
export function listLots(processId: number): Lot[] {
  return lots.filter((l) => l.processId === processId && l.status !== 'COMPLETED').map(toLot)
}
export function countLots(): Record<number, number> {
  const out: Record<number, number> = {}
  processes.forEach((p) => { out[p.id] = lots.filter((l) => l.processId === p.id && l.status !== 'COMPLETED').length })
  return out
}
export function startLot(lotId: number, equipmentId: number, workerName: string) {
  const lot = lots.find((l) => l.id === lotId)
  if (!lot) throw new ApiError('LOT_NOT_FOUND', 'LOT을 찾을 수 없습니다.')
  if (lot.status !== 'WAITING') throw new ApiError('INVALID_LOT_TRANSITION', '대기 상태의 LOT만 시작할 수 있습니다.')
  const target = equip(equipmentId)
  if (!target || target.processId !== lot.processId) throw new ApiError('EQUIPMENT_MISMATCH', '이 공정의 설비를 선택해야 합니다.')
  const needs = boms.filter((b) => b.productId === lot.itemId && b.processId === lot.processId).sort((a, b) => a.materialId - b.materialId)
  const short = needs.find((b) => stock[b.materialId] < b.perUnit * lot.quantity)
  if (short) {
    const m = item(short.materialId)
    throw new ApiError('INSUFFICIENT_STOCK', `${m.name} 재고가 부족합니다. 필요 ${(short.perUnit * lot.quantity).toLocaleString()}${m.unit}, 현재 ${stock[short.materialId].toLocaleString()}${m.unit}`)
  }
  needs.forEach((b) => addLedger(b.materialId, -b.perUnit * lot.quantity, `${proc(lot.processId)!.name} 투입`, lot.lotNumber))
  lot.status = 'IN_PROGRESS'
  lot.equipmentId = equipmentId
  lot.startedAt = now()
  addHistory(lot, 'START', workerName, lot.processId, null, null)
}
export function completeLot(lotId: number, good: number, defect: number, workerName: string) {
  const lot = lots.find((l) => l.id === lotId)
  if (!lot) throw new ApiError('LOT_NOT_FOUND', 'LOT을 찾을 수 없습니다.')
  if (lot.status !== 'IN_PROGRESS') throw new ApiError('INVALID_LOT_TRANSITION', '진행 중인 LOT만 완료할 수 있습니다.')
  if (!Number.isInteger(good) || !Number.isInteger(defect) || good < 0 || defect < 0) throw new ApiError('INVALID_QUANTITY', '수량은 0 이상의 정수여야 합니다.')
  if (good + defect !== lot.quantity) throw new ApiError('QUANTITY_MISMATCH', `양품과 불량의 합이 투입 수량 ${lot.quantity.toLocaleString()}개와 같아야 합니다.`)
  const current = proc(lot.processId)!
  addHistory(lot, 'COMPLETE', workerName, lot.processId, good, defect)
  lot.quantity = good
  lot.equipmentId = null
  lot.startedAt = null
  const next = processes.find((p) => p.sequence === current.sequence + 1)
  if (next) {
    lot.processId = next.id
    lot.status = 'WAITING'
    return
  }
  lot.processId = null
  lot.status = 'COMPLETED'
  addLedger(lot.itemId, good, '완제품 입고', lot.lotNumber)
}
export function traceLot(lotNumber: string) {
  const lot = lots.find((l) => l.lotNumber === lotNumber.trim().toUpperCase())
  if (!lot) throw new ApiError('LOT_NOT_FOUND', 'LOT을 찾을 수 없습니다.')
  return { lot: toLot(lot), histories: histories.filter((h) => h.lotNumber === lot.lotNumber), materialInputs: [], inspections: [] }
}
export function listLotNumbers(): string[] {
  return lots.map((l) => l.lotNumber).reverse()
}
