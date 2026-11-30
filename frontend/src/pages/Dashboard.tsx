import { connected, getDashboard, getWorkOrders } from '../api'
import { BarChart, LineChart, Sparkline } from '../components/charts'
import { Card, PageHead, ScoreBar, fmt, useLoad } from '../components/ui'

export function DashboardPage() {
  const [d] = useLoad(getDashboard)
  const [orders] = useLoad(getWorkOrders)
  if (!d) return null

  return (
    <div className="page">
      <PageHead title="대시보드" desc="오늘의 생산 현황" connected={connected.dashboard} />
      <div className="grid-3">
        <Card>
          <div className="label">오늘 생산 수량</div>
          <div className="row" style={{ margin: '4px 0 8px' }}>
            <span className="big num">{fmt(d.todayGood)}</span>
            <span className="label up num">+{d.todayDelta} ({((d.todayDelta / (d.todayGood - d.todayDelta)) * 100).toFixed(1)}%)</span>
          </div>
          <LineChart data={d.todaySeries} color="var(--up)" />
        </Card>
        <Card>
          <div className="label">불량률</div>
          <div className="row" style={{ margin: '4px 0 8px' }}>
            <span className="big num">{d.defectRate}%</span>
            <span className="label down num">{d.defectDelta}%p</span>
          </div>
          <LineChart data={d.defectSeries} color="var(--down)" />
        </Card>
        <Card>
          <div className="col" style={{ gap: 18 }}>
            {d.utilization.map((u) => (
              <div key={u.name} className="row" style={{ gap: 14 }}>
                <Sparkline data={u.series} color={u.delta >= 0 ? 'var(--up)' : 'var(--down)'} />
                <div>
                  <div className="label">{u.name}</div>
                  <div className="row" style={{ gap: 6 }}>
                    <span className="num" style={{ fontWeight: 600 }}>{u.value}{u.name.includes('률') ? '%' : ''}</span>
                    <span className={`label num ${u.delta >= 0 ? 'up' : 'down'}`}>{u.delta >= 0 ? '+' : ''}{u.delta}{u.name.includes('률') ? '%p' : ''}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </Card>
      </div>
      <div className="split">
        <Card title="시간대별 생산 수량" right={<span className="caption">개</span>}>
          <BarChart data={d.hourly} muted={4} />
        </Card>
        <div className="col" style={{ gap: 16 }}>
          <Card title="설비 가동 점수">
            <div className="col" style={{ gap: 16 }}>
              {d.scores.map((s) => (
                <div key={s.name}>
                  <div className="row between" style={{ marginBottom: 8 }}><span className="label">{s.name}</span><span className="label num" style={{ color: 'var(--blue500)' }}>{s.score}</span></div>
                  <ScoreBar value={s.score} />
                </div>
              ))}
            </div>
          </Card>
          <Card title="작업지시 진행">
            {orders?.length === 0 && <div className="caption">발행한 작업지시가 없습니다</div>}
            <div className="col" style={{ gap: 14 }}>
              {orders?.slice(0, 4).map((o) => (
                <div key={o.id}>
                  <div className="row between" style={{ marginBottom: 8 }}><span className="label">{o.orderNumber} · {o.itemName}</span><span className="label num" style={{ color: 'var(--blue500)' }}>{o.progress}%</span></div>
                  <ScoreBar value={o.progress} />
                </div>
              ))}
            </div>
          </Card>
        </div>
      </div>
    </div>
  )
}
