import { useEffect, useRef, useState } from 'react'
import { askAssistant, connected } from '../api'
import type { AssistantAnswer } from '../api/types'
import { Button, Card, PageHead, fmtTime } from '../components/ui'

interface Message { id: number; role: 'me' | 'bot'; text: string; answer?: AssistantAnswer }
const quick = ['자재 재고 얼마나 남았어?', '지금 멈춘 설비 있어?', '작업지시 진행 상황 알려줘']

export function Assistant() {
  const [messages, setMessages] = useState<Message[]>([{ id: 0, role: 'bot', text: '재고, 설비 상태, 작업지시를 조회해서 답해 드려요. 조회만 할 수 있고 데이터를 바꾸지는 않아요.' }])
  const [input, setInput] = useState('')
  const [busy, setBusy] = useState(false)
  const end = useRef<HTMLDivElement>(null)
  useEffect(() => {
    end.current?.scrollIntoView({ block: 'nearest' })
  }, [messages])

  async function send(text: string) {
    const question = text.trim()
    if (!question || busy) return
    setInput('')
    setBusy(true)
    setMessages((prev) => [...prev, { id: Date.now(), role: 'me', text: question }])
    const answer = await askAssistant(question)
    setMessages((prev) => [...prev, { id: Date.now() + 1, role: 'bot', text: answer.text, answer }])
    setBusy(false)
  }

  return (
    <div className="page" style={{ maxWidth: 760 }}>
      <PageHead title="어시스턴트" desc="화면을 찾아 들어가지 않고 문장으로 조회" connected={connected.assistant} />
      <Card>
        <div className="chat">
          {messages.map((m) => (
            <div key={m.id} className={`bubble ${m.role}`}>
              {m.text}
              {m.answer && m.answer.evidence.length > 0 && (
                <div className="evidence">
                  {m.answer.evidence.map((e) => <div key={e.label} className="kv"><span>{e.label}</span><span className="num">{e.value}</span></div>)}
                </div>
              )}
              {m.answer && <div className="caption" style={{ marginTop: 8 }}>조회 시각 {fmtTime(m.answer.queriedAt)}</div>}
            </div>
          ))}
          <div ref={end} />
        </div>
        <div className="row wrap" style={{ margin: '16px 0 12px' }}>
          {quick.map((q) => <Button key={q} variant="tertiary" size="sm" onClick={() => send(q)}>{q}</Button>)}
        </div>
        <form className="row" onSubmit={(e) => { e.preventDefault(); send(input) }}>
          <input className="input" placeholder="질문을 입력하세요" value={input} onChange={(e) => setInput(e.target.value)} />
          <Button type="submit" disabled={!input.trim() || busy}>보내기</Button>
        </form>
      </Card>
    </div>
  )
}
