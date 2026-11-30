import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { getNotifications, resetDemo } from '../api'
import { Icon } from './Icon'
import { Button, useLoad, useToast, useWorker, workers } from './ui'

const nav = [
  { group: '현황', items: [{ to: '/', label: '대시보드', icon: 'home' }] },
  {
    group: '생산',
    items: [
      { to: '/work-orders', label: '작업지시', icon: 'work-order' },
      { to: '/work', label: '작업', icon: 'play' },
      { to: '/stocks', label: '재고', icon: 'inventory' },
      { to: '/lots', label: 'LOT 이력', icon: 'lot' },
    ],
  },
  {
    group: '설비와 분석',
    items: [
      { to: '/equipment', label: '설비 모니터링', icon: 'equipment' },
      { to: '/notifications', label: '알림', icon: 'bell' },
      { to: '/reports', label: '리포트', icon: 'report' },
      { to: '/assistant', label: '어시스턴트', icon: 'chat' },
    ],
  },
]

export function Layout() {
  const { worker, setWorker } = useWorker()
  const toast = useToast()
  const navigate = useNavigate()
  const [notifications] = useLoad(getNotifications)
  const unread = notifications?.some((n) => !n.read)

  async function onReset() {
    await resetDemo()
    toast('시연 데이터를 처음 상태로 되돌렸습니다')
    navigate(0)
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark"><Icon name="report" size={22} color="#fff" /></span>
          MES
        </div>
        {nav.map((g) => (
          <div key={g.group}>
            <div className="nav-group">{g.group}</div>
            {g.items.map((i) => (
              <NavLink key={i.to} to={i.to} end={i.to === '/'} className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
                <Icon name={i.icon} size={22} />
                {i.label}
              </NavLink>
            ))}
          </div>
        ))}
      </aside>
      <div className="main">
        <header className="topbar">
          <Button variant="tertiary" size="sm" onClick={onReset}><Icon name="refresh" size={16} color="var(--grey700)" />초기화</Button>
          <span className="spacer" />
          <select className="input sm" value={worker} onChange={(e) => setWorker(e.target.value)} aria-label="작업자 선택">
            {workers.map((w) => <option key={w}>{w}</option>)}
          </select>
          <button className="icon-btn" type="button" onClick={() => navigate('/notifications')} aria-label="알림">
            <Icon name="bell" size={22} />
            {unread && <span className="dot" />}
          </button>
          <button className="icon-btn" type="button" onClick={() => navigate('/auth')} aria-label="역할 선택">
            <Icon name="user" size={22} />
          </button>
        </header>
        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
