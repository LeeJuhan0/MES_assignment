import type { ReactNode } from 'react'

const D = 'var(--icon)'
const stroke = { stroke: 'currentColor', strokeWidth: 2.6, strokeLinecap: 'round', strokeLinejoin: 'round', fill: 'none' } as const
const inner = { stroke: '#fff', strokeLinecap: 'round', strokeLinejoin: 'round', fill: 'none' } as const

const paths: Record<string, ReactNode> = {
  home: <path d="M3.5 11.2 12 3.5l8.5 7.7V20a1 1 0 0 1-1 1H15v-6.5H9V21H4.5a1 1 0 0 1-1-1z" fill="currentColor" stroke="currentColor" strokeWidth={1.5} strokeLinejoin="round" />,
  'work-order': (<><rect x="4.5" y="4" width="15" height="17.5" rx="3" fill="currentColor" /><rect x="8.5" y="2" width="7" height="4.5" rx="1.75" fill="currentColor" stroke="#fff" strokeWidth={1.2} /><path d="M8.5 11.5h7M8.5 15.5h4.5" {...inner} strokeWidth={2} /></>),
  lot: (<><rect x="3.5" y="9" width="17" height="12" rx="2.5" fill="currentColor" /><rect x="2" y="3.5" width="20" height="5" rx="1.75" fill="currentColor" /><path d="M10 13h4" {...inner} strokeWidth={2} /></>),
  inventory: (<><rect x="3.5" y="3.5" width="17" height="4.6" rx="1.8" fill="currentColor" /><rect x="3.5" y="9.7" width="17" height="4.6" rx="1.8" fill="currentColor" /><rect x="3.5" y="15.9" width="17" height="4.6" rx="1.8" fill="currentColor" /></>),
  equipment: (<><circle cx="12" cy="12" r="7" fill="currentColor" />{[0, 45, 90, 135].map((a) => <rect key={a} x="10.25" y="2" width="3.5" height="20" rx="1.5" fill="currentColor" transform={`rotate(${a} 12 12)`} />)}<circle cx="12" cy="12" r="2.8" fill="#fff" /></>),
  report: (<><rect x="3.5" y="12" width="4.6" height="9" rx="1.6" fill="currentColor" /><rect x="9.7" y="4" width="4.6" height="17" rx="1.6" fill="currentColor" /><rect x="15.9" y="8.5" width="4.6" height="12.5" rx="1.6" fill="currentColor" /></>),
  bell: (<><path d="M12 2.8a6.2 6.2 0 0 1 6.2 6.2v3.9l1.9 3.4a1 1 0 0 1-.87 1.5H4.77a1 1 0 0 1-.87-1.5l1.9-3.4V9A6.2 6.2 0 0 1 12 2.8z" fill="currentColor" /><path d="M9.6 19.4a2.4 2.4 0 0 0 4.8 0z" fill="currentColor" /></>),
  clock: (<><circle cx="12" cy="12" r="9" fill="currentColor" /><path d="M12 7.2V12l3.2 2" {...inner} strokeWidth={2.2} /></>),
  alert: (<><path d="M12 4.2 20.6 19.5H3.4z" fill="currentColor" stroke="currentColor" strokeWidth={2.4} strokeLinejoin="round" /><path d="M12 9.5v4.2" {...inner} strokeWidth={2.2} /><circle cx="12" cy="17" r="1.25" fill="#fff" /></>),
  'check-circle': (<><circle cx="12" cy="12" r="9" fill="currentColor" /><path d="M7.8 12.4l2.9 2.9 5.6-6" {...inner} strokeWidth={2.4} /></>),
  user: (<><circle cx="12" cy="7.8" r="4.3" fill="currentColor" /><path d="M3.8 20.6a8.2 8.2 0 0 1 16.4 0 .9.9 0 0 1-.9.9H4.7a.9.9 0 0 1-.9-.9z" fill="currentColor" /></>),
  chat: (<><path d="M12 3.5c5 0 9 3.4 9 7.6s-4 7.6-9 7.6c-1 0-2-.1-2.900-.4L5 20.500l.9-3.500C4.100 15.600 3 13.500 3 11.100c0-4.200 4-7.600 9-7.600z" fill="currentColor" /><path d="M8.500 11.200h.01M12 11.200h.01M15.500 11.200h.01" {...inner} strokeWidth={2.4} /></>),
  play: <path d="M8 5.5 18.5 12 8 18.500z" fill="currentColor" stroke="currentColor" strokeWidth={2.6} strokeLinejoin="round" />,
  pause: (<><rect x="5.5" y="4.5" width="5" height="15" rx="1.8" fill="currentColor" /><rect x="13.5" y="4.5" width="5" height="15" rx="1.8" fill="currentColor" /></>),
  trash: (<><rect x="5.5" y="8.2" width="13" height="13.3" rx="2.5" fill="currentColor" /><rect x="3.5" y="4.3" width="17" height="2.9" rx="1.45" fill="currentColor" /><rect x="9" y="2.2" width="6" height="3.4" rx="1.3" fill="currentColor" /><path d="M10 12v5.5M14 12v5.5" {...inner} strokeWidth={1.8} /></>),
  search: (<><circle cx="10.8" cy="10.8" r="6.3" {...stroke} /><path d="M15.600 15.600l4.700 4.700" {...stroke} /></>),
  plus: <path d="M12 4.5v15M4.500 12h15" {...stroke} />,
  close: <path d="M5.500 5.500l13 13M18.500 5.500l-13 13" {...stroke} />,
  'chevron-right': <path d="M9 5l7 7-7 7" {...stroke} />,
  'chevron-down': <path d="M5 9l7 7 7-7" {...stroke} />,
  download: <path d="M12 4v11M7 10.500l5 5 5-5M5 20h14" {...stroke} />,
  refresh: <path d="M19.500 12a7.500 7.500 0 1 1-2.200-5.300M19.500 4.500v4h-4" {...stroke} />,
}

export type IconName = keyof typeof paths

export function Icon({ name, size = 24, color = D }: { name: string; size?: number; color?: string }) {
  return (
    <svg width={size} height={size} viewBox="0 0 24 24" fill="none" style={{ color, flex: 'none' }} aria-hidden>
      {paths[name]}
    </svg>
  )
}
