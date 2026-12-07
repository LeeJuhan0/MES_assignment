import { useState } from 'react'
import { connected, getStockHistories, getStocks, receiveStock } from '../api'
import { Icon } from '../components/Icon'
import { Button, Card, Chip, Field, Modal, PageHead, errorMessage, fmt, fmtTime, useLoad, useToast } from '../components/ui'

export function Stocks() {
  const toast = useToast()
  const [stocks, reloadStocks] = useLoad(getStocks)
  const [selected, setSelected] = useState(1)
  const [histories, reloadHistories] = useLoad(() => getStockHistories(selected), [selected])
  const [open, setOpen] = useState(false)
  const [quantity, setQuantity] = useState('')
  const [expiresOn, setExpiresOn] = useState('')
  const [error, setError] = useState('')
  const current = stocks?.find((s) => s.itemId === selected)

  async function onReceive() {
    try {
      await receiveStock(selected, Number(quantity), expiresOn)
      toast(`${current?.itemName} 입고를 등록했습니다`, `${fmt(Number(quantity))}${current?.unit}`)
      setOpen(false)
      setQuantity('')
      setExpiresOn('')
      setError('')
      reloadStocks()
      reloadHistories()
    } catch (e) {
      setError(errorMessage(e))
    }
  }

  return (
    <div className="page">
      <PageHead title="재고" desc="품목별 현재고와 변동 내역" connected={connected.stocks}>
        <Button onClick={() => setOpen(true)}><Icon name="plus" size={18} color="#fff" />입고 등록</Button>
      </PageHead>
      <div className="split">
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>품목</th><th>구분</th><th className="right">현재고</th><th className="right">안전재고</th></tr>
            </thead>
            <tbody>
              {stocks?.map((s) => (
                <tr key={s.itemId} className={`clickable ${s.itemId === selected ? 'selected' : ''}`} onClick={() => setSelected(s.itemId)}>
                  <td className="strong">{s.itemName}<div className="caption">{s.itemCode}</div></td>
                  <td><Chip>{s.type === 'RAW' ? '자재' : '완제품'}</Chip></td>
                  <td className="right num strong">
                    {fmt(s.quantity)}{s.unit}
                    {s.quantity < s.safetyQuantity && <div><Chip tone="red">안전재고 미달</Chip></div>}
                  </td>
                  <td className="right num muted">{s.safetyQuantity ? `${fmt(s.safetyQuantity)}${s.unit}` : '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <Card title={`${current?.itemName ?? ''} 변동 내역`}>
          {histories?.length === 0 && <div className="empty">변동 내역이 없습니다</div>}
          {histories?.map((l) => (
            <div key={l.id} className="kv">
              <span>{l.reason}{l.lotNumber && <> · {l.lotNumber}</>}<div className="caption">{fmtTime(l.occurredAt)}</div></span>
              <span className={`num ${l.delta > 0 ? 'up' : 'down'}`}>{l.delta > 0 ? '+' : ''}{fmt(l.delta)}{current?.unit}</span>
            </div>
          ))}
        </Card>
      </div>
      {open && (
        <Modal title="입고 등록" onClose={() => setOpen(false)}>
          <Field label="품목">
            <select className="input" value={selected} onChange={(e) => setSelected(Number(e.target.value))}>
              {stocks?.filter((s) => s.type === 'RAW').map((s) => <option key={s.itemId} value={s.itemId}>{s.itemName}</option>)}
            </select>
          </Field>
          <Field label={`수량 (${current?.unit ?? ''})`} error={error}>
            <input className={`input ${error ? 'error' : ''}`} inputMode="numeric" placeholder="수량을 입력하세요" value={quantity} onChange={(e) => setQuantity(e.target.value)} autoFocus />
          </Field>
          <Field label="사용 기한 (선택)" help="사용 기한 순 품목은 기한이 빠른 원료 LOT 부터 투입합니다">
            <input className="input" type="date" value={expiresOn} onChange={(e) => setExpiresOn(e.target.value)} />
          </Field>
          <div className="modal-actions">
            <Button variant="tertiary" onClick={() => setOpen(false)}>취소</Button>
            <Button onClick={onReceive} disabled={!quantity}>등록</Button>
          </div>
        </Modal>
      )}
    </div>
  )
}
