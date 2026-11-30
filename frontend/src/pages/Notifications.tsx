import { connected, getNotifications, readAllNotifications, readNotification } from '../api'
import type { NotificationKind } from '../api/types'
import { Button, Card, Chip, PageHead, fmtAgo, useLoad } from '../components/ui'

const kind: Record<NotificationKind, { label: string; tone?: 'red' | 'blue' | 'orange'; color: string }> = {
  EQUIPMENT_STOPPED: { label: '설비 정지', tone: 'red', color: 'var(--up)' },
  TELEMETRY_OUT_OF_RANGE: { label: '측정값 이상', tone: 'orange', color: 'var(--orange500)' },
  LOW_STOCK: { label: '안전재고 미달', tone: 'orange', color: 'var(--orange500)' },
  BATCH_FAILED: { label: '배치 실패', tone: 'red', color: 'var(--up)' },
  WORK_DONE: { label: '작업 완료', tone: 'blue', color: 'var(--down)' },
}

export function Notifications() {
  const [list, reload] = useLoad(getNotifications)
  const unread = list?.filter((n) => !n.read).length ?? 0

  return (
    <div className="page">
      <PageHead title="알림" desc={`읽지 않은 알림 ${unread}건`} connected={connected.notifications}>
        <Button variant="tertiary" size="sm" disabled={unread === 0} onClick={() => readAllNotifications().then(reload)}>모두 읽음</Button>
      </PageHead>
      <Card>
        {list?.map((n) => {
          const k = kind[n.kind]
          return (
            <div key={n.id} className={`feed-item ${n.read ? '' : 'unread'}`}>
              <span className="avatar" style={{ background: `color-mix(in srgb, ${k.color} 15%, transparent)` }}><i style={{ background: k.color }} /></span>
              <div style={{ flex: 1 }}>
                <div className="row">
                  <span className="label">{n.source}</span>
                  <Chip tone={k.tone}>{k.label}</Chip>
                </div>
                <div className="caption">{fmtAgo(n.occurredAt)}</div>
                <div className="feed-title">{n.title}</div>
                <div className="feed-body">{n.body}</div>
              </div>
              {!n.read && <Button variant="secondary" size="sm" onClick={() => readNotification(n.id).then(reload)}>읽음</Button>}
            </div>
          )
        })}
      </Card>
    </div>
  )
}
