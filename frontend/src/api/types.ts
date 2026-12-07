export type LotStatus = 'WAITING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED' | 'HOLD' | 'SCRAPPED'
export type ItemType = 'RAW' | 'PRODUCT'
export type HistoryAction = 'CREATE' | 'START' | 'COMPLETE' | 'CANCEL'
export type EquipmentState = 'RUNNING' | 'IDLE' | 'STOPPED'
export type NotificationKind = 'EQUIPMENT_STOPPED' | 'TELEMETRY_OUT_OF_RANGE' | 'LOW_STOCK' | 'BATCH_FAILED' | 'WORK_DONE'

export interface Item { id: number; code: string; name: string; type: ItemType; unit: string; lotSize: number | null }
export interface Process { id: number; code: string; name: string; sequence: number }
export interface Equipment { id: number; name: string; processId: number }
export interface Stock { itemId: number; itemCode: string; itemName: string; type: ItemType; unit: string; quantity: number; safetyQuantity: number }
export interface StockHistory { id: number; itemId: number; delta: number; reason: string; lotNumber: string | null; occurredAt: string }
export interface WorkOrder { id: number; orderNumber: string; itemName: string; quantity: number; dueDate: string; createdAt: string; lotCount: number; completedLotCount: number; goodQuantity: number; progress: number; cancelled: boolean }
export interface MaterialCheck { itemId: number; itemName: string; unit: string; required: number; available: number; shortage: number }
export interface Lot { id: number; lotNumber: string; workOrderNumber: string; itemName: string; unit: string; quantity: number; processId: number | null; processCode: string | null; processName: string; status: LotStatus; equipmentName: string | null; startedAt: string | null }
export interface LotHistory { id: number; lotNumber: string; processName: string; equipmentName: string | null; workerName: string; action: HistoryAction; goodQuantity: number | null; defectQuantity: number | null; occurredAt: string }
export interface MaterialInput { id: number; materialLotNumber: string; itemName: string; unit: string; quantity: number; processName: string; occurredAt: string }
export interface Inspection { id: number; viscosity: number; colorDifference: number; result: 'PASS' | 'FAIL'; workerName: string; inspectedAt: string }
export interface LotTrace { lot: Lot; histories: LotHistory[]; materialInputs: MaterialInput[]; inspections: Inspection[] }
export interface EquipmentStatus { id: number; name: string; processName: string; state: EquipmentState; stopReason: string | null; lotNumber: string | null; temperature: number[]; pressure: number[]; count: number; lastReceivedAt: string }
export interface Notification { id: number; kind: NotificationKind; source: string; title: string; body: string; occurredAt: string; read: boolean }
export interface DailyResult { date: string; input: number; good: number; defect: number; yieldRate: number }
export interface Report { period: 'DAY' | 'WEEK' | 'MONTH'; results: DailyResult[]; defects: { type: string; count: number }[]; hourly: { label: string; value: number }[] }
export interface Dashboard { todayGood: number; todayDelta: number; todaySeries: number[]; defectRate: number; defectDelta: number; defectSeries: number[]; utilization: { name: string; value: number; delta: number; series: number[] }[]; scores: { name: string; score: number }[]; hourly: { label: string; value: number }[] }
export interface AssistantAnswer { text: string; queriedAt: string; evidence: { label: string; value: string }[] }

export class ApiError extends Error {
  code: string
  constructor(code: string, message: string) {
    super(message)
    this.code = code
  }
}
