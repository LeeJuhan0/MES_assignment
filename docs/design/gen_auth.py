DARK, GREY, RED, BLUE = "#1A1F29", "#121F33", "#DE2B39", "#3182F6"
F = 'font-family="Inter"'
def T(x, y, s, size=13, w=600, fill=DARK, op=0.89, anchor="start"):
    return f'<text x="{x}" y="{y}" {F} font-size="{size}" font-weight="{w}" fill="{fill}" fill-opacity="{op}" text-anchor="{anchor}">{s}</text>'
def G(x, y, s, size=13, w=500, anchor="start"): return T(x, y, s, size, w, GREY, 0.47, anchor)
def C(x, y, s, col, size=13, w=600, anchor="start"): return T(x, y, s, size, w, col, 1, anchor)
W, H, PAD = 400, 640, 32
def screen(i, name, body):
    x, y = 40 + (i % 3) * 440, 96 + (i // 3) * 720
    return f'<g id="auth/{name}" transform="translate({x} {y})">' + G(0, -14, name, 13, 600) + f'<rect x="0.5" y="0.5" width="{W}" height="{H}" rx="20" fill="#fff" stroke="#E5E8EB"/>' + body + '</g>'
def logo(y=48):
    return f'<rect x="{PAD}" y="{y}" width="36" height="36" rx="10" fill="{BLUE}"/><rect x="{PAD+9}" y="{y+18}" width="4.5" height="9" rx="1.5" fill="#fff"/><rect x="{PAD+15.75}" y="{y+9}" width="4.5" height="18" rx="1.5" fill="#fff"/><rect x="{PAD+22.5}" y="{y+14}" width="4.5" height="13" rx="1.5" fill="#fff"/>' + T(PAD + 46, y + 24, "MES", 17, 700, "#191F28", 1)
def field(y, label, value, placeholder=True, state="default", helper=None):
    stroke = {"default": "#E5E8EB", "focus": BLUE, "error": RED}[state]; sw = 1 if state == "default" else 2
    s = T(PAD, y, label, 13, 600) + f'<rect x="{PAD}" y="{y+10}" width="{W-2*PAD}" height="48" rx="12" fill="#fff" stroke="{stroke}" stroke-width="{sw}"/>'
    s += (G(PAD + 16, y + 39, value, 15, 400) if placeholder else T(PAD + 16, y + 39, value, 15, 400))
    if helper: s += C(PAD, y + 78, helper, RED if state == "error" else GREY, 12, 500) if state == "error" else G(PAD, y + 78, helper, 12, 500)
    return s
def button(y, label, kind="primary"):
    fill, col, op = {"primary": (BLUE, "#fff", 1), "secondary": ("#E8F3FF", BLUE, 1), "disabled": ("#E5E8EB", "#8B95A1", 1)}[kind]
    return f'<rect x="{PAD}" y="{y}" width="{W-2*PAD}" height="52" rx="12" fill="{fill}"/>' + C(W / 2, y + 32, label, col, 16, 600, "middle")
def check(y, label, on=True):
    box = f'<rect x="{PAD}" y="{y}" width="20" height="20" rx="6" fill="{BLUE}"/><path d="M{PAD+5.5} {y+10.3}l3 3 6-6.3" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"/>' if on else f'<rect x="{PAD+0.75}" y="{y+0.75}" width="18.5" height="18.5" rx="5.5" stroke="#D1D6DB" stroke-width="1.5"/>'
    return box + T(PAD + 30, y + 15, label, 14, 500)
def head(title, sub, y=132):
    return T(PAD, y, title, 24, 700, "#191F28", 1) + G(PAD, y + 28, sub, 14, 500)

b = T(40, 56, "Auth", 20, 700, "#191F28", 1)
# 1 login
s = logo() + head("로그인", "사번과 비밀번호를 입력해 주세요") + field(204, "사번", "예: 20261127") + field(294, "비밀번호", "비밀번호 입력") + check(384, "로그인 상태 유지") + button(432, "로그인")
s += G(W / 2 - 8, 520, "비밀번호 재설정", 13, 500, "end") + f'<path d="M{W/2} 509v14" stroke="#E5E8EB"/>' + G(W / 2 + 8, 520, "계정 신청", 13, 500)
b += screen(0, "Login", s)
# 2 login error
s = logo() + head("로그인", "사번과 비밀번호를 입력해 주세요") + field(204, "사번", "20261127", False) + field(294, "비밀번호", "••••••••", False, "error", "사번 또는 비밀번호가 맞지 않습니다") + check(400, "로그인 상태 유지") + button(448, "로그인")
s += G(W / 2 - 8, 536, "비밀번호 재설정", 13, 500, "end") + f'<path d="M{W/2} 525v14" stroke="#E5E8EB"/>' + G(W / 2 + 8, 536, "계정 신청", 13, 500)
b += screen(1, "Login Error", s)
# 3 signup
s = head("계정 신청", "관리자가 승인하면 사용할 수 있어요", 64) + field(120, "이름", "홍길동", False) + field(206, "사번", "20261127", False, "focus")
s += T(PAD, 292, "역할", 13, 600) + f'<rect x="{PAD}" y="302" width="{W-2*PAD}" height="40" rx="8" fill="#022047" fill-opacity="0.05"/><rect x="{PAD+3}" y="305" width="80" height="34" rx="7" fill="#fff" stroke="#0D194A" stroke-opacity="0.06"/>'
for i, r in enumerate(["작업자", "반장", "생산관리", "품질"]):
    cx = PAD + 43 + i * 84
    s += T(cx, 327, r, 13, 600, anchor="middle") if i == 0 else G(cx, 327, r, 13, 600, "middle")
s += field(366, "비밀번호", "8자 이상, 영문과 숫자 포함", True, "default") + field(452, "비밀번호 확인", "비밀번호 다시 입력") + check(536, "개인정보 수집에 동의합니다", False) + button(572, "계정 신청", "disabled")
b += screen(2, "Sign Up", s)
# 4 reset
s = logo() + head("비밀번호 재설정", "사번을 입력하면 관리자에게 요청을 보내요") + field(204, "사번", "예: 20261127", True, "default", "임시 비밀번호는 관리자가 직접 전달합니다") + button(312, "재설정 요청") + f'<rect x="{PAD}" y="376" width="{W-2*PAD}" height="52" rx="12" fill="#F2F4F6"/>' + T(W / 2, 408, "로그인으로 돌아가기", 16, 600, "#4E5968", 1, "middle")
b += screen(3, "Reset Password", s)
# 5 pending
cx = W / 2
s = f'<circle cx="{cx}" cy="200" r="36" fill="{BLUE}" fill-opacity="0.12"/><circle cx="{cx}" cy="200" r="20" fill="{BLUE}"/><path d="M{cx-8.5} {200.5}l6 6 11.5-12.5" stroke="#fff" stroke-width="3" stroke-linecap="round" stroke-linejoin="round"/>'
s += T(cx, 280, "신청을 접수했어요", 22, 700, "#191F28", 1, "middle") + G(cx, 308, "관리자가 승인하면 로그인할 수 있어요", 14, 500, "middle")
s += f'<rect x="{PAD}" y="344" width="{W-2*PAD}" height="88" rx="12" fill="#F9FAFB"/>' + G(PAD + 20, 374, "사번") + T(W - PAD - 20, 374, "20261127", 13, 600, anchor="end") + G(PAD + 20, 410, "역할") + T(W - PAD - 20, 410, "작업자", 13, 600, anchor="end") + button(556, "로그인으로 돌아가기", "secondary")
b += screen(4, "Sign Up Done", s)
# 6 role select (과제 제출본)
s = logo() + head("역할 선택", "제출본은 로그인 없이 역할만 골라요")
roles = [("생산관리자", "작업지시 발행, 실적과 재고 확인"), ("작업자", "LOT 작업 시작과 완료 입력"), ("반장", "라인 현황 확인, 보류 처리"), ("품질 담당자", "불량 등록, LOT 이력 추적"), ("전산 관리자", "기준정보와 사용자 관리")]
for i, (n, d) in enumerate(roles):
    y = 196 + i * 72; sel = i == 1
    s += f'<rect x="{PAD}" y="{y}" width="{W-2*PAD}" height="62" rx="12" fill="{"#E8F3FF" if sel else "#fff"}" stroke="{BLUE if sel else "#E5E8EB"}" stroke-width="{2 if sel else 1}"/>'
    s += f'<circle cx="{PAD+31}" cy="{y+31}" r="17" fill="{BLUE}" fill-opacity="{0.9 if sel else 0.12}"/><circle cx="{PAD+31}" cy="{y+26.5}" r="5" fill="{"#fff" if sel else BLUE}"/><path d="M{PAD+21} {y+41}a10 10 0 0 1 20 0z" fill="{"#fff" if sel else BLUE}"/>'
    s += T(PAD + 60, y + 27, n, 15, 600) + G(PAD + 60, y + 46, d, 12, 500) + f'<path d="M{W-PAD-22} {y+25}l6 6-6 6" stroke="{BLUE if sel else "#B0B8C1"}" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>'
s += button(564, "작업자로 시작")
b += screen(5, "Role Select", s)
tw, th = 40 + 3 * 440, 96 + 2 * 720
open("auth.svg", "w").write(f'<svg xmlns="http://www.w3.org/2000/svg" width="{tw}" height="{th}" viewBox="0 0 {tw} {th}" fill="none"><rect width="{tw}" height="{th}" fill="#F2F4F6"/>{b}</svg>')
