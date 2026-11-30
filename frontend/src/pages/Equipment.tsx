import { useEffect, useState } from 'react'
import { connected, getEquipmentStatuses } from '../api'
import type { EquipmentState, EquipmentStatus } from '../api/types'
import { LineChart } from '../components/charts'
import { Badge, Card, Chip, PageHead, fmt, fmtAgo } from '../components/ui'

const stateBadge: Record<EquipmentState, ['progress' | 'waiting' | 'scrap', string]> = {
  RUNNING: ['progress', '가동'],
  IDLE: ['waiting', '대기'],
  STOPPED: ['scrap', '정지'],
}

export function EquipmentPage() {
  const [list, setList] = useState<EquipmentStatus[]>([])
  useEffect(() => {
    let alive = true
    const load = () => getEquipmentStatuses().then((d) => alive && setList(d))
    load()
    const timer = setInterval(load, 1000)
    return () => {
      alive = false
      clearInterval(timer)
    }
  }, [])
  const running = list.filter((e) => e.state === 'RUNNING').length

  return (
    <div className="page">
      <PageHead title="설비 모니터링" desc="설비가 1초마다 보내는 온도, 압력, 생산 카운트" connected={connected.equipment}>
        <Chip tone="blue">가동 {running}</Chip>
        <Chip tone="red">정지 {list.filter((e) => e.state === 'STOPPED').length}</Chip>
        <Chip>대기 {list.filter((e) => e.state === 'IDLE').length}</Chip>
      </PageHead>
      <div className="grid-3">
        {list.map((e) => {
          const [tone, label] = stateBadge[e.state]
          const t = e.temperature[e.temperature.length - 1]
          const p = e.pressure[e.pressure.length - 1]
          const color = e.state === 'STOPPED' ? 'var(--up)' : 'var(--down)'
          return (
            <Card key={e.id} title={e.name} right={<Badge tone={tone}>{label}</Badge>}>
              <div className="caption" style={{ marginTop: -10, marginBottom: 12 }}>
                {e.processName} · {e.lotNumber ?? '작업 없음'} · 수신 {fmtAgo(e.lastReceivedAt)}
              </div>
              {e.stopReason && <div style={{ marginBottom: 12 }}><Chip tone="red">{e.stopReason}</Chip></div>}
              <div className="grid-2" style={{ gap: 12 }}>
                <div>
                  <div className="caption">온도</div>
                  <div className="mid num">{t.toFixed(1)}<span className="caption"> ℃</span></div>
                  <LineChart data={e.temperature} color={color} width={160} height={56} />
                </div>
                <div>
                  <div className="caption">압력</div>
                  <div className="mid num">{p.toFixed(1)}<span className="caption"> bar</span></div>
                  <LineChart data={e.pressure} color="var(--down)" width={160} height={56} />
                </div>
              </div>
              <hr className="divider" style={{ margin: '12px 0' }} />
              <div className="kv"><span>생산 카운트</span><span className="num">{fmt(e.count)}개</span></div>
            </Card>
          )
        })}
      </div>
    </div>
  )
}
