import { useState } from 'react'
import { connected, getReport } from '../api'
import type { Report } from '../api/types'
import { BarChart } from '../components/charts'
import { Icon } from '../components/Icon'
import { Button, Card, PageHead, ScoreBar, Segmented, fmt, useLoad, useToast } from '../components/ui'

export function Reports() {
  const toast = useToast()
  const [period, setPeriod] = useState<Report['period']>('DAY')
  const [r] = useLoad(() => getReport(period), [period])
  const total = r?.defects.reduce((s, d) => s + d.count, 0) ?? 0

  return (
    <div className="page">
      <PageHead title="리포트" desc="기간별 생산 실적과 수율" connected={connected.reports}>
        <Segmented value={period} onChange={setPeriod} options={[{ value: 'DAY', label: '일' }, { value: 'WEEK', label: '주' }, { value: 'MONTH', label: '월' }]} />
        <Button variant="tertiary" size="sm" onClick={() => toast('엑셀 내려받기는 API 연결 후에 동작합니다')}><Icon name="download" size={16} color="var(--grey700)" />엑셀</Button>
      </PageHead>
      {r && (
        <>
          <div className="split">
            <Card title="양품 수량" right={<span className="caption">개</span>}>
              <BarChart data={r.results.map((x) => ({ label: x.date.replace(' 주', ''), value: x.good }))} />
            </Card>
            <Card title="불량 유형">
              <div className="col" style={{ gap: 16 }}>
                {r.defects.map((d) => (
                  <div key={d.type}>
                    <div className="row between" style={{ marginBottom: 8 }}><span className="label">{d.type}</span><span className="label num">{fmt(d.count)}건 · {total ? Math.round((d.count / total) * 100) : 0}%</span></div>
                    <ScoreBar value={total ? (d.count / total) * 100 : 0} />
                  </div>
                ))}
              </div>
            </Card>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>기간</th><th className="right">투입</th><th className="right">양품</th><th className="right">불량</th><th className="right">수율</th></tr>
              </thead>
              <tbody>
                {[...r.results].reverse().map((x) => (
                  <tr key={x.date}>
                    <td className="strong num">{x.date}</td>
                    <td className="right num">{fmt(x.input)}</td>
                    <td className="right num">{fmt(x.good)}</td>
                    <td className="right num up">{fmt(x.defect)}</td>
                    <td className="right num strong">{x.yieldRate}%</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  )
}
