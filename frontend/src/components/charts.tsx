import { useId } from 'react'

function scale(data: number[], w: number, h: number, pad = 0) {
  const lo = Math.min(...data)
  const hi = Math.max(...data)
  const span = hi - lo || 1
  return data.map((v, i) => [pad + (i * (w - pad * 2)) / Math.max(1, data.length - 1), h - ((v - lo) / span) * h] as const)
}

export function LineChart({ data, color, width = 280, height = 96, dot = true }: { data: number[]; color: string; width?: number; height?: number; dot?: boolean }) {
  const id = useId()
  const top = 12
  const pts = scale(data, width - 14, height - top).map(([x, y]) => [x, y + top] as const)
  const line = 'M' + pts.map(([x, y]) => `${x.toFixed(1)} ${y.toFixed(1)}`).join(' L')
  const [ex, ey] = pts[pts.length - 1]
  const base = top + (height - top) * 0.72
  return (
    <svg width="100%" viewBox={`0 0 ${width} ${height + 8}`} fill="none" role="img" aria-label="추이 차트">
      <defs>
        <linearGradient id={id} x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stopColor={color} stopOpacity="0.28" />
          <stop offset="1" stopColor={color} stopOpacity="0" />
        </linearGradient>
      </defs>
      <path d={`M0 ${base} H${width}`} stroke="var(--grey300)" strokeDasharray="3 3" />
      <path d={`${line} L${ex.toFixed(1)} ${height + 8} L${pts[0][0].toFixed(1)} ${height + 8} Z`} fill={`url(#${id})`} />
      <path d={line} stroke={color} strokeWidth={1.6} strokeLinecap="round" strokeLinejoin="round" />
      {dot && (
        <>
          <circle cx={ex} cy={ey} r={9} fill={color} fillOpacity={0.15} />
          <circle cx={ex} cy={ey} r={3} fill={color} />
        </>
      )}
    </svg>
  )
}

export function Sparkline({ data, color }: { data: number[]; color: string }) {
  return (
    <div style={{ width: 72, flex: 'none' }}>
      <LineChart data={data} color={color} width={72} height={30} dot={false} />
    </div>
  )
}

export function BarChart({ data, height = 190, muted }: { data: { label: string; value: number }[]; height?: number; muted?: number }) {
  const width = 40 * data.length
  const max = Math.max(...data.map((d) => d.value)) * 1.08 || 1
  return (
    <svg width="100%" viewBox={`0 0 ${width} ${height + 28}`} fill="none" role="img" aria-label="막대 차트">
      {[0, 1, 2, 3, 4].map((i) => (
        <path key={i} d={`M0 ${(i * height) / 4 + 0.5} H${width}`} stroke="var(--grid)" />
      ))}
      {data.map((d, i) => {
        const h = (d.value / max) * height
        return (
          <g key={d.label}>
            <rect x={i * 40 + 12} y={height - h} width={16} height={h} rx={4} fill={i === muted ? '#D4D9E1' : 'var(--blue500)'} />
            <text x={i * 40 + 20} y={height + 20} textAnchor="middle" fontSize={12} fontWeight={500} fill="rgba(18,31,51,0.47)">{d.label}</text>
          </g>
        )
      })}
    </svg>
  )
}
