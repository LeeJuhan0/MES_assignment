import { useEffect, useState } from 'react'
import { cancelWorkOrder, checkMaterials, connected, createWorkOrder, getItems, getWorkOrders } from '../api'
import type { MaterialCheck, WorkOrder } from '../api/types'
import { Icon } from '../components/Icon'
import { Button, Chip, Field, Modal, PageHead, ScoreBar, errorMessage, fmt, fmtTime, useLoad, useToast, useWorker } from '../components/ui'

export function WorkOrders() {
  const toast = useToast()
  const { worker } = useWorker()
  const [orders, reload] = useLoad(getWorkOrders)
  const [items] = useLoad(getItems)
  const products = items?.filter((i) => i.type === 'PRODUCT') ?? []
  const [open, setOpen] = useState(false)
  const [itemId, setItemId] = useState(3)
  const [quantity, setQuantity] = useState('1000')
  const [dueDate, setDueDate] = useState(() => new Date(Date.now() + 4 * 86400000).toISOString().slice(0, 10))
  const [checks, setChecks] = useState<MaterialCheck[]>([])
  const [error, setError] = useState('')
  const product = products.find((p) => p.id === itemId)
  const qty = Number(quantity)
  const lotCount = product?.lotSize && qty > 0 ? Math.ceil(qty / product.lotSize) : 0

  useEffect(() => {
    if (!open || !(qty > 0)) {
      setChecks([])
      return
    }
    checkMaterials(itemId, qty).then(setChecks)
  }, [open, itemId, qty])

  async function onCreate() {
    try {
      await createWorkOrder(itemId, qty, dueDate, worker)
      toast('작업지시를 발행했습니다', `${product?.name} ${fmt(qty)}${product?.unit ?? ''}, LOT ${lotCount}개`)
      setOpen(false)
      setError('')
      reload()
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  async function onCancel(order: WorkOrder) {
    if (!window.confirm(`${order.orderNumber} 발행을 취소할까요?`)) return
    try {
      await cancelWorkOrder(order.id, worker)
      toast('작업지시 발행을 취소했습니다', order.orderNumber)
    } catch (e) {
      toast('취소할 수 없습니다', errorMessage(e))
    }
    reload()
  }

  return (
    <div className="page">
      <PageHead title="작업지시" desc="발행한 작업지시와 진행률" connected={connected.workOrders}>
        <Button onClick={() => setOpen(true)}><Icon name="plus" size={18} color="#fff" />작업지시 발행</Button>
      </PageHead>
      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>작업지시</th><th>품목</th><th className="right">수량</th><th>납기</th><th>LOT</th><th style={{ width: 220 }}>진행률</th><th></th></tr>
          </thead>
          <tbody>
            {orders?.map((o) => (
              <tr key={o.id}>
                <td className="strong">{o.orderNumber}<div className="caption">{fmtTime(o.createdAt)}</div></td>
                <td>{o.itemName}</td>
                <td className="right num">{fmt(o.quantity)}</td>
                <td className="num">{o.dueDate}</td>
                <td className="num">{o.completedLotCount} / {o.lotCount}</td>
                <td>
                  <div className="row"><div style={{ flex: 1 }}><ScoreBar value={o.progress} /></div><span className="label num" style={{ color: 'var(--blue500)', width: 40, textAlign: 'right' }}>{o.progress}%</span></div>
                </td>
                <td className="right">
                  {o.cancelled && <Chip tone="red">취소됨</Chip>}
                  {!o.cancelled && o.progress === 0 && <Button variant="tertiary" size="sm" onClick={() => onCancel(o)}>발행 취소</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {orders?.length === 0 && <div className="empty">발행한 작업지시가 없습니다. 오른쪽 위의 버튼으로 발행해 보세요.</div>}
      </div>
      {open && (
        <Modal title="작업지시 발행" onClose={() => setOpen(false)}>
          <Field label="품목">
            <select className="input" value={itemId} onChange={(e) => setItemId(Number(e.target.value))}>
              {products.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
            </select>
          </Field>
          <Field label={`수량 (${product?.unit ?? '개'})`} help={lotCount ? `LOT 크기 ${fmt(product!.lotSize!)}${product!.unit} 기준으로 LOT ${lotCount}개가 만들어집니다` : undefined} error={error}>
            <input className={`input ${error ? 'error' : ''}`} inputMode="numeric" value={quantity} onChange={(e) => setQuantity(e.target.value)} />
          </Field>
          <Field label="납기">
            <input className="input" type="date" value={dueDate} onChange={(e) => setDueDate(e.target.value)} />
          </Field>
          {checks.length > 0 && (
            <div className="card flat" style={{ padding: 16 }}>
              <div className="label" style={{ marginBottom: 6 }}>소요 자재</div>
              {checks.map((c) => (
                <div key={c.itemId} className="kv">
                  <span>{c.itemName}</span>
                  <span className="row num">
                    {fmt(c.required)}{c.unit} / 현재 {fmt(c.available)}{c.unit}
                    {c.shortage > 0 ? <Chip tone="red">부족 {fmt(c.shortage)}{c.unit}</Chip> : <Chip tone="blue">충분</Chip>}
                  </span>
                </div>
              ))}
            </div>
          )}
          <div className="modal-actions">
            <Button variant="tertiary" onClick={() => setOpen(false)}>취소</Button>
            <Button onClick={onCreate} disabled={!(qty > 0)}>발행</Button>
          </div>
        </Modal>
      )}
    </div>
  )
}
