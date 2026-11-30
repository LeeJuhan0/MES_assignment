import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { connected } from '../api'
import { Icon } from '../components/Icon'
import { Button, Field, MockTag, Segmented } from '../components/ui'

type Mode = 'role' | 'login' | 'signup' | 'reset' | 'done'
const roles = [
  { name: '생산관리자', desc: '작업지시 발행, 실적과 재고 확인' },
  { name: '작업자', desc: 'LOT 작업 시작과 완료 입력' },
  { name: '반장', desc: '라인 현황 확인, 보류 처리' },
  { name: '품질 담당자', desc: '불량 등록, LOT 이력 추적' },
  { name: '전산 관리자', desc: '기준정보와 사용자 관리' },
]

function Logo() {
  return (
    <div className="brand" style={{ padding: 0 }}>
      <span className="brand-mark"><Icon name="report" size={22} color="#fff" /></span>
      MES
    </div>
  )
}

export function Auth() {
  const navigate = useNavigate()
  const [mode, setMode] = useState<Mode>('role')
  const [role, setRole] = useState('작업자')
  const [signupRole, setSignupRole] = useState('작업자')
  const [agree, setAgree] = useState(false)
  const [failed, setFailed] = useState(false)

  return (
    <div className="auth-bg">
      <div className="auth-card">
        {mode !== 'done' && <Logo />}
        {mode === 'role' && (
          <>
            <div>
              <h1 className="auth-title">역할 선택</h1>
              <p className="page-desc">제출본은 로그인 없이 역할만 골라요</p>
            </div>
            <div className="col" style={{ gap: 10 }}>
              {roles.map((r) => (
                <button key={r.name} type="button" className={`role ${r.name === role ? 'on' : ''}`} onClick={() => setRole(r.name)}>
                  <span className="role-icon"><Icon name="user" size={20} color={r.name === role ? '#fff' : 'var(--blue500)'} /></span>
                  <span style={{ flex: 1 }}>
                    <span className="label" style={{ fontSize: 15, display: 'block' }}>{r.name}</span>
                    <span className="caption">{r.desc}</span>
                  </span>
                  <Icon name="chevron-right" size={20} color={r.name === role ? 'var(--blue500)' : '#B0B8C1'} />
                </button>
              ))}
            </div>
            <Button block onClick={() => navigate('/')}>{role}로 시작</Button>
            <div className="link-row"><button type="button" onClick={() => setMode('login')}>로그인 화면 보기</button></div>
          </>
        )}
        {mode === 'login' && (
          <>
            <div>
              <h1 className="auth-title">로그인 <MockTag connected={connected.auth} /></h1>
              <p className="page-desc">사번과 비밀번호를 입력해 주세요</p>
            </div>
            <Field label="사번"><input className="input" placeholder="예: 20261127" /></Field>
            <Field label="비밀번호" error={failed ? '사번 또는 비밀번호가 맞지 않습니다' : undefined}>
              <input className={`input ${failed ? 'error' : ''}`} type="password" placeholder="비밀번호 입력" />
            </Field>
            <label className="check"><input type="checkbox" defaultChecked />로그인 상태 유지</label>
            <Button block onClick={() => setFailed(true)}>로그인</Button>
            <div className="link-row">
              <button type="button" onClick={() => setMode('reset')}>비밀번호 재설정</button>
              <button type="button" onClick={() => setMode('signup')}>계정 신청</button>
              <button type="button" onClick={() => setMode('role')}>역할 선택</button>
            </div>
          </>
        )}
        {mode === 'signup' && (
          <>
            <div>
              <h1 className="auth-title">계정 신청 <MockTag connected={connected.auth} /></h1>
              <p className="page-desc">관리자가 승인하면 사용할 수 있어요</p>
            </div>
            <Field label="이름"><input className="input" placeholder="이름 입력" /></Field>
            <Field label="사번"><input className="input" placeholder="예: 20261127" /></Field>
            <div className="field">
              <span>역할</span>
              <Segmented value={signupRole} onChange={setSignupRole} options={['작업자', '반장', '생산관리', '품질'].map((v) => ({ value: v, label: v }))} />
            </div>
            <Field label="비밀번호"><input className="input" type="password" placeholder="8자 이상, 영문과 숫자 포함" /></Field>
            <Field label="비밀번호 확인"><input className="input" type="password" placeholder="비밀번호 다시 입력" /></Field>
            <label className="check"><input type="checkbox" checked={agree} onChange={(e) => setAgree(e.target.checked)} />개인정보 수집에 동의합니다</label>
            <Button block disabled={!agree} onClick={() => setMode('done')}>계정 신청</Button>
            <div className="link-row"><button type="button" onClick={() => setMode('login')}>로그인으로 돌아가기</button></div>
          </>
        )}
        {mode === 'reset' && (
          <>
            <div>
              <h1 className="auth-title">비밀번호 재설정 <MockTag connected={connected.auth} /></h1>
              <p className="page-desc">사번을 입력하면 관리자에게 요청을 보내요</p>
            </div>
            <Field label="사번" help="임시 비밀번호는 관리자가 직접 전달합니다"><input className="input" placeholder="예: 20261127" /></Field>
            <Button block onClick={() => setMode('done')}>재설정 요청</Button>
            <Button block variant="tertiary" onClick={() => setMode('login')}>로그인으로 돌아가기</Button>
          </>
        )}
        {mode === 'done' && (
          <>
            <div style={{ display: 'grid', placeItems: 'center', gap: 12, padding: '48px 0 24px', textAlign: 'center' }}>
              <span style={{ width: 72, height: 72, borderRadius: 999, background: 'rgba(49,130,246,0.12)', display: 'grid', placeItems: 'center' }}>
                <Icon name="check-circle" size={44} color="var(--blue500)" />
              </span>
              <h1 className="auth-title" style={{ fontSize: 22 }}>신청을 접수했어요</h1>
              <p className="page-desc" style={{ margin: 0 }}>관리자가 승인하면 로그인할 수 있어요</p>
            </div>
            <Button block variant="secondary" onClick={() => setMode('login')}>로그인으로 돌아가기</Button>
          </>
        )}
      </div>
    </div>
  )
}
