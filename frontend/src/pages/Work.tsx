import { useState } from 'react'
import { completeLot, connected, getEquipments, getLotCounts, getLots, getProcesses, startLot } from '../api'
import type { Lot } from '../api/types'
import { Button, Field, Modal, PageHead, StatusBadge, Tabs, errorMessage, fmt, fmtTime, useLoad, useToast, useWorker } from '../components/ui'

export function Work() {
  const toast = useToast()
  const { worker } = useWorker()
  const [processId, setProcessId] = useState(1)
  const [processes] = useLoad(getProcesses)
  const [equipments] = useLoad(getEquipments)
  const [counts, reloadCounts] = useLoad(getLotCounts)
  const [lots, reloadLots] = useLoad(() => getLots(processId), [processId])
  const [starting, setStarting] = useState<Lot | null>(null)
  const [completing, setCompleting] = useState<Lot | null>(null)
  const [equipmentId, setEquipmentId] = useState(0)
  const [good, setGood] = useState('')
  const [defect, setDefect] = useState('0')
  const [viscosity, setViscosity] = useState('')
  const [colorDifference, setColorDifference] = useState('')
  const [error, setError] = useState('')
  const options = equipments?.filter((e) => e.processId === processId) ?? []
  const processName = processes?.find((p) => p.id === processId)?.name ?? ''

  function reload() {
    reloadLots()
    reloadCounts()
  }
  function openStart(lot: Lot) {
    setError('')
    setEquipmentId(options[0]?.id ?? 0)
    setStarting(lot)
  }
  function openComplete(lot: Lot) {
    setError('')
    setGood(String(lot.quantity))
    setDefect('0')
    setViscosity('')
    setColorDifference('')
    setCompleting(lot)
  }
  async function onStart() {
    if (!starting) return
    try {
      await startLot(starting.id, equipmentId, worker)
      toast(`${starting.lotNumber} ${processName} 작업을 시작했습니다`)
      setStarting(null)
      reload()
    } catch (e) {
      setError(errorMessage(e))
    }
  }
  async function onComplete() {
    if (!completing) return
    try {
      const inspecting = completing.processCode === 'INSPECTION'
      if (inspecting && (!viscosity || !colorDifference)) {
        setError('점도와 색차를 입력해야 합니다.')
        return
      }
      const done = await completeLot(completing.id, Number(good), Number(defect), worker, inspecting ? { viscosity: Number(viscosity), colorDifference: Number(colorDifference) } : undefined)
      if (inspecting && done.processCode === 'TINTING') toast(`${completing.lotNumber} 검사에 불합격했습니다`, '조색 공정으로 되돌렸습니다')
      else toast(`${completing.lotNumber} ${processName} 작업을 완료했습니다`, `양품 ${fmt(Number(good))}${completing.unit}, 불량 ${fmt(Number(defect))}${completing.unit}`)
      setCompleting(null)
      reload()
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  return (
    <div className="page">
      <PageHead title="작업" desc="공정별 대기와 진행 중 LOT" connected={connected.lots} />
      <Tabs value={processId} onChange={setProcessId} options={(processes ?? []).map((p) => ({ value: p.id, label: p.name, count: counts?.[p.id] }))} />
      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>LOT 번호</th><th>품목</th><th className="right">수량</th><th>상태</th><th>설비</th><th>시작 시각</th><th className="right">동작</th></tr>
          </thead>
          <tbody>
            {lots?.map((l) => (
              <tr key={l.id}>
                <td className="strong">{l.lotNumber}<div className="caption">{l.workOrderNumber}</div></td>
                <td>{l.itemName}</td>
                <td className="right num">{fmt(l.quantity)}{l.unit}</td>
                <td><StatusBadge status={l.status} /></td>
                <td>{l.equipmentName ?? <span className="muted">-</span>}</td>
                <td className="num">{l.startedAt ? fmtTime(l.startedAt) : <span className="muted">-</span>}</td>
                <td className="right">
                  {l.status === 'WAITING' && <Button size="sm" onClick={() => openStart(l)}>작업 시작</Button>}
                  {l.status === 'IN_PROGRESS' && <Button size="sm" variant="secondary" onClick={() => openComplete(l)}>작업 완료</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {lots?.length === 0 && <div className="empty">{processName} 공정에 대기 중이거나 진행 중인 LOT이 없습니다</div>}
      </div>
      {starting && (
        <Modal title={`${processName} 작업 시작`} onClose={() => setStarting(null)}>
          <div className="card flat" style={{ padding: 16 }}>
            <div className="kv"><span>LOT 번호</span><span>{starting.lotNumber}</span></div>
            <div className="kv"><span>품목</span><span>{starting.itemName}</span></div>
            <div className="kv"><span>수량</span><span className="num">{fmt(starting.quantity)}{starting.unit}</span></div>
            <div className="kv"><span>작업자</span><span>{worker}</span></div>
          </div>
          <Field label="설비" error={error}>
            <select className={`input ${error ? 'error' : ''}`} value={equipmentId} onChange={(e) => setEquipmentId(Number(e.target.value))}>
              {options.map((e) => <option key={e.id} value={e.id}>{e.name}</option>)}
            </select>
          </Field>
          <div className="modal-actions">
            <Button variant="tertiary" onClick={() => setStarting(null)}>취소</Button>
            <Button onClick={onStart}>작업 시작</Button>
          </div>
        </Modal>
      )}
      {completing && (
        <Modal title={`${processName} 작업 완료`} onClose={() => setCompleting(null)}>
          <div className="card flat" style={{ padding: 16 }}>
            <div className="kv"><span>LOT 번호</span><span>{completing.lotNumber}</span></div>
            <div className="kv"><span>투입 수량</span><span className="num">{fmt(completing.quantity)}{completing.unit}</span></div>
            <div className="kv"><span>설비</span><span>{completing.equipmentName}</span></div>
          </div>
          <div className="grid-2">
            <Field label={`양품 (${completing.unit})`}>
              <input className="input" inputMode="numeric" value={good} onChange={(e) => { setGood(e.target.value); setDefect(String(Math.max(0, completing.quantity - Number(e.target.value)))) }} />
            </Field>
            <Field label={`불량 (${completing.unit})`}>
              <input className="input" inputMode="numeric" value={defect} onChange={(e) => { setDefect(e.target.value); setGood(String(Math.max(0, completing.quantity - Number(e.target.value)))) }} />
            </Field>
          </div>
          {completing.processCode === 'INSPECTION' && (
            <div className="grid-2">
              <Field label="점도 (KU)">
                <input className="input" inputMode="decimal" value={viscosity} onChange={(e) => setViscosity(e.target.value)} />
              </Field>
              <Field label="색차 (ΔE)">
                <input className="input" inputMode="decimal" value={colorDifference} onChange={(e) => setColorDifference(e.target.value)} />
              </Field>
            </div>
          )}
          {error && <small className="help error">{error}</small>}
          <div className="modal-actions">
            <Button variant="tertiary" onClick={() => setCompleting(null)}>취소</Button>
            <Button onClick={onComplete}>작업 완료</Button>
          </div>
        </Modal>
      )}
    </div>
  )
}
