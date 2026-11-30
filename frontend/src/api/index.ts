import * as store from '../mocks/store'
import * as data from '../mocks/data'
import type { AssistantAnswer, Report } from './types'

export const connected = {
  stocks: false,
  workOrders: false,
  lots: false,
  lotHistory: false,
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

export const getItems = () => mock(() => store.items)
export const getProcesses = () => mock(() => store.processes)
export const getEquipments = () => mock(() => store.equipments)

export const getStocks = () => mock(() => store.listStocks())
export const getStockLedgers = (itemId: number) => mock(() => store.listLedgers(itemId))
export const receiveStock = (itemId: number, quantity: number) => mock(() => store.receive(itemId, quantity))

export const getWorkOrders = () => mock(() => store.listWorkOrders())
export const checkMaterials = (itemId: number, quantity: number) => mock(() => store.checkMaterials(itemId, quantity))
export const createWorkOrder = (itemId: number, quantity: number, dueDate: string, workerName: string) => mock(() => store.createWorkOrder(itemId, quantity, dueDate, workerName))

export const getLots = (processId: number) => mock(() => store.listLots(processId))
export const getLotCounts = () => mock(() => store.countLots())
export const startLot = (lotId: number, equipmentId: number, workerName: string) => mock(() => store.startLot(lotId, equipmentId, workerName))
export const completeLot = (lotId: number, good: number, defect: number, workerName: string) => mock(() => store.completeLot(lotId, good, defect, workerName))
export const getLotTrace = (lotNumber: string) => mock(() => store.traceLot(lotNumber))
export const getLotNumbers = () => mock(() => store.listLotNumbers())

export const getEquipmentStatuses = () => mock(() => data.equipmentStatuses())
export const getNotifications = () => mock(() => data.listNotifications())
export const readNotification = (id: number) => mock(() => data.markRead(id))
export const readAllNotifications = () => mock(() => data.markAllRead())
export const getDashboard = () => mock(() => data.dashboard())
export const getReport = (period: Report['period']) => mock(() => data.report(period))

export const resetDemo = () => mock(() => store.reset())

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
