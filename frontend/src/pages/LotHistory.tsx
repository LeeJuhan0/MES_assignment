import { useState } from 'react'
import { connected, getLotNumbers, getLotTrace } from '../api'
import type { LotTrace } from '../api/types'
import { Icon } from '../components/Icon'
import { Button, Card, PageHead, StatusBadge, errorMessage, fmt, fmtTime, useLoad } from '../components/ui'

const actionLabel = { CREATE: '생성', START: '시작', COMPLETE: '완료', CANCEL: '취소' }
const dotClass = { CREATE: 'create', START: '', COMPLETE: 'done', CANCEL: '' }

export function LotHistoryPage() {
  const [numbers] = useLoad(getLotNumbers)
  const [query, setQuery] = useState('')
  const [trace, setTrace] = useState<LotTrace | null>(null)
  const [error, setError] = useState('')

  async function search(lotNumber: string) {
    setQuery(lotNumber)
    try {
      setTrace(await getLotTrace(lotNumber))
      setError('')
    } catch (e) {
      setTrace(null)
      setError(errorMessage(e))
    }
  }

  return (
    <div className="page">
      <PageHead title="LOT 이력" desc="LOT 번호로 공정, 설비, 작업자 이력을 추적" connected={connected.lotHistory} />
      <Card>
        <form className="row" onSubmit={(e) => { e.preventDefault(); search(query) }}>
          <input className={`input ${error ? 'error' : ''}`} placeholder="LOT 번호를 입력하세요" value={query} onChange={(e) => setQuery(e.target.value)} />
          <Button type="submit" disabled={!query}><Icon name="search" size={18} color="#fff" />조회</Button>
        </form>
        {error && <small className="help error" style={{ display: 'block', marginTop: 8 }}>{error}</small>}
        {numbers && numbers.length > 0 && (
          <div className="row wrap" style={{ marginTop: 14 }}>
            <span className="caption">최근 LOT</span>
            {numbers.slice(0, 6).map((n) => <Button key={n} size="sm" variant="tertiary" onClick={() => search(n)}>{n}</Button>)}
          </div>
        )}
        {numbers?.length === 0 && <div className="caption" style={{ marginTop: 14 }}>아직 LOT이 없습니다. 작업지시를 발행하면 LOT이 만들어집니다.</div>}
      </Card>
      {trace && (
        <div className="split">
          <Card title="이력">
            <div className="timeline">
              {trace.histories.map((h, i) => (
                <div key={h.id} className="tl-row">
                  <div className="tl-rail">
                    <span className={`tl-dot ${dotClass[h.action]}`} />
                    {i < trace.histories.length - 1 && <span className="tl-line" />}
                  </div>
                  <div className="tl-body">
                    <div className="label">{h.processName} {actionLabel[h.action]}</div>
                    <div className="caption">{fmtTime(h.occurredAt)} · {h.workerName}{h.equipmentName && <> · {h.equipmentName}</>}</div>
                    {h.goodQuantity !== null && (
                      <div className="caption" style={{ marginTop: 4 }}>양품 <b className="down">{fmt(h.goodQuantity)}</b>{trace.lot.unit}, 불량 <b className="up">{fmt(h.defectQuantity ?? 0)}</b>{trace.lot.unit}</div>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </Card>
          <Card title={trace.lot.lotNumber} right={<StatusBadge status={trace.lot.status} />}>
            <div className="kv"><span>작업지시</span><span>{trace.lot.workOrderNumber}</span></div>
            <div className="kv"><span>품목</span><span>{trace.lot.itemName}</span></div>
            <div className="kv"><span>현재 수량</span><span className="num">{fmt(trace.lot.quantity)}{trace.lot.unit}</span></div>
            <div className="kv"><span>현재 공정</span><span>{trace.lot.processName}</span></div>
            <div className="kv"><span>이력 건수</span><span className="num">{trace.histories.length}건</span></div>
          </Card>
        </div>
      )}
      {trace && trace.materialInputs.length > 0 && (
        <Card title="투입 원료">
          <div className="table-wrap">
            <table>
              <thead><tr><th>원료 LOT</th><th>원료</th><th className="right">투입량</th><th>공정</th><th>투입 시각</th></tr></thead>
              <tbody>
                {trace.materialInputs.map((m) => (
                  <tr key={m.id}><td className="strong">{m.materialLotNumber}</td><td>{m.itemName}</td><td className="right num">{fmt(m.quantity)}{m.unit}</td><td>{m.processName}</td><td className="num">{fmtTime(m.occurredAt)}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}
      {trace && trace.inspections.length > 0 && (
        <Card title="검사 기록">
          <div className="table-wrap">
            <table>
              <thead><tr><th>판정</th><th className="right">점도 (KU)</th><th className="right">색차 (ΔE)</th><th>검사자</th><th>검사 시각</th></tr></thead>
              <tbody>
                {trace.inspections.map((x) => (
                  <tr key={x.id}><td className={x.result === 'PASS' ? 'strong down' : 'strong up'}>{x.result === 'PASS' ? '합격' : '불합격'}</td><td className="right num">{x.viscosity}</td><td className="right num">{x.colorDifference}</td><td>{x.workerName}</td><td className="num">{fmtTime(x.inspectedAt)}</td></tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}
    </div>
  )
}
