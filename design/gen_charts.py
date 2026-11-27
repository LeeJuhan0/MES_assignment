import random, math
random.seed(7)
DARK, GREY, RED, BLUE = "#1A1F29", "#121F33", "#DE2B39", "#2272EB"
CR, CB = "#EF3341", "#3182F6"
F = 'font-family="Inter"'
def T(x, y, s, size=13, w=600, fill=DARK, op=0.89, anchor="start"):
    return f'<text x="{x}" y="{y}" {F} font-size="{size}" font-weight="{w}" fill="{fill}" fill-opacity="{op}" text-anchor="{anchor}">{s}</text>'
def G(x, y, s, size=12, w=500, anchor="start"): return T(x, y, s, size, w, GREY, 0.47, anchor)
def C(x, y, s, col, size=13, w=600, anchor="start"): return T(x, y, s, size, w, col, 1, anchor)
def svg(w, h, body, defs=""):
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}" fill="none"><defs>{defs}</defs><rect width="{w}" height="{h}" fill="#fff"/>{body}</svg>'
def walk(n, drift, vol):
    v, out = 0, []
    for _ in range(n):
        v += drift + random.uniform(-vol, vol); out.append(v)
    return out
def spark(gid, x, y, w, h, col, drift, n=40, halo=True):
    d = walk(n, drift, 1.0); lo, hi = min(d), max(d)
    pts = [(x + i * w / (n - 1), y + h - (v - lo) / (hi - lo) * h) for i, v in enumerate(d)]
    line = "M" + " L".join(f"{px:.1f} {py:.1f}" for px, py in pts)
    base = y + h * 0.72
    area = line + f" L{pts[-1][0]:.1f} {y+h+6} L{pts[0][0]:.1f} {y+h+6} Z"
    ex, ey = pts[-1]
    s = f'<path d="M{x} {base} H{x+w+14}" stroke="#D1D6DB" stroke-width="1" stroke-dasharray="3 3"/>'
    s += f'<path d="{area}" fill="url(#{gid})"/><path d="{line}" stroke="{col}" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>'
    if halo: s += f'<circle cx="{ex:.1f}" cy="{ey:.1f}" r="9" fill="{col}" fill-opacity="0.15"/><circle cx="{ex:.1f}" cy="{ey:.1f}" r="3" fill="{col}"/>'
    return s
def grad(gid, col): return f'<linearGradient id="{gid}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{col}" stop-opacity="0.28"/><stop offset="1" stop-color="{col}" stop-opacity="0"/></linearGradient>'

# ---------- charts ----------
b, defs = "", grad("gr", RED) + grad("gb", BLUE)
b += T(40, 56, "Chart", 20, 700, "#191F28", 1)
b += f'<g id="chart/line-up">' + T(40, 104, "오늘 생산 수량") + T(40, 130, "1,240", 20, 600) + C(104, 129, "+94 (8.2%)", RED) + spark("gr", 40, 150, 240, 96, RED, 0.5) + G(40, 284, "목표") + C(40, 302, "1,200", BLUE) + G(110, 284, "양품") + C(110, 302, "1,205", RED) + G(180, 284, "불량") + C(180, 302, "35", BLUE) + '</g>'
b += f'<g id="chart/line-down">' + T(360, 104, "불량률") + T(360, 130, "2.8%", 20, 600) + C(416, 129, "-0.4%p", BLUE) + spark("gb", 360, 150, 240, 96, BLUE, -0.4) + '</g>'
rows = [("사출 가동률", "92.4%", "+1.2%p", RED, "gr", 0.3), ("조립 가동률", "88.1%", "-2.6%p", BLUE, "gb", -0.3), ("검사 대기 LOT", "14", "-3", BLUE, "gb", -0.2)]
b += '<g id="chart/sparkline-list">'
for i, (n, v, dl, col, gid, dr) in enumerate(rows):
    yy = 96 + i * 62
    b += spark(gid, 680, yy, 64, 30, col, dr, 30, i == 0) + T(770, yy + 12, n) + T(770, yy + 34, v, 15, 600) + C(770 + len(v) * 9 + 8, yy + 34, dl, col)
b += '</g>'
# candle + volume
cx0, cy0, cw, ch = 40, 400, 520, 190
b += '<g id="chart/range-candle">' + T(40, 372, "일별 사이클 타임 범위") + G(40, 390, "일봉")
for i in range(6): b += f'<path d="M{cx0} {cy0+i*ch/5:.1f} H{cx0+cw}" stroke="#F4F5F8" stroke-width="1"/>'
n = 56; price = walk(n + 1, -0.05, 1.6); lo, hi = min(price) - 2, max(price) + 2
Y = lambda v: cy0 + ch - (v - lo) / (hi - lo) * ch
for i in range(n):
    o, c = price[i], price[i + 1]; col = CR if c >= o else CB
    x = cx0 + 6 + i * (cw - 12) / (n - 1)
    hi_, lo_ = max(o, c) + random.uniform(0.2, 1.4), min(o, c) - random.uniform(0.2, 1.4)
    top, bot = Y(max(o, c)), Y(min(o, c))
    b += f'<path d="M{x:.1f} {Y(hi_):.1f} V{Y(lo_):.1f}" stroke="{col}" stroke-width="1" stroke-linecap="round"/><rect x="{x-2.5:.1f}" y="{top:.1f}" width="5" height="{max(bot-top,1.5):.1f}" rx="1" fill="{col}"/>'
    vh = random.uniform(6, 22)
    b += f'<rect x="{x-3:.1f}" y="{cy0+ch+44-vh:.1f}" width="6" height="{vh:.1f}" fill="#D4D9E1"/>'
for i, lab in enumerate(["26년 9월", "26년 10월", "26년 11월"]): b += G(cx0 + 4 + i * 215, cy0 + ch + 64, lab)
b += '</g>'
# bar chart
bx0, by0, bw, bh = 640, 400, 320, 190
b += '<g id="chart/bar">' + T(640, 372, "시간대별 생산 수량") + G(640, 390, "개")
for i in range(5): b += f'<path d="M{bx0} {by0+i*bh/4:.1f} H{bx0+bw}" stroke="#F4F5F8" stroke-width="1"/>'
vals = [62, 88, 104, 97, 40, 110, 121, 115, 96, 78]
for i, v in enumerate(vals):
    x = bx0 + 10 + i * 31; h = v / 130 * bh; col = CB if i != 4 else "#D4D9E1"
    b += f'<rect x="{x}" y="{by0+bh-h:.1f}" width="16" height="{h:.1f}" rx="4" fill="{col}"/>'
for i, lab in enumerate(["8시", "11시", "14시", "17시"]): b += G(bx0 + 10 + i * 93, by0 + bh + 22, lab)
b += '</g>'
# score bars
b += '<g id="chart/score-bar">' + T(40, 716, "설비 가동 점수")
for i, (n_, sc) in enumerate([("사출 1호기", 72), ("사출 2호기", 57), ("조립 1라인", 91)]):
    x = 40 + i * 200
    b += T(x, 746, n_, 13, 600) + f'<rect x="{x}" y="760" width="160" height="4" rx="2" fill="#F2F4F6"/><rect x="{x}" y="760" width="{160*sc/100:.0f}" height="4" rx="2" fill="{CB}"/>' + C(x, 784, str(sc), BLUE)
b += '</g>'
open("charts.svg", "w").write(svg(1000, 820, b, defs))

# ---------- line & control ----------
b = T(40, 56, "Line", 20, 700, "#191F28", 1)
lines = [("Divider  #E5E8EB 1px", '<path d="M40 {y} H440" stroke="#E5E8EB" stroke-width="1"/>'),
         ("Divider subtle  rgba(2,32,71,0.05) 1px", '<path d="M40 {y} H440" stroke="#022047" stroke-opacity="0.05" stroke-width="1"/>'),
         ("Grid  #F4F5F8 1px", '<path d="M40 {y} H440" stroke="#F4F5F8" stroke-width="1"/>'),
         ("Baseline  #D1D6DB 1px dash 3", '<path d="M40 {y} H440" stroke="#D1D6DB" stroke-width="1" stroke-dasharray="3 3"/>'),
         ("Chart line  1.6px round", '<path d="M40 {y} H440" stroke="#2272EB" stroke-width="1.6" stroke-linecap="round"/>'),
         ("Tab underline  2px", '<path d="M40 {y} H440" stroke="#1A1F29" stroke-width="2"/>'),
         ("Icon stroke  2.6px round", '<path d="M40 {y} H440" stroke="#181F2B" stroke-width="2.6" stroke-linecap="round"/>')]
for i, (lab, p) in enumerate(lines):
    y = 100 + i * 44
    b += f'<g id="line/{i}">' + G(40, y - 10, lab) + p.format(y=y) + '</g>'
b += T(520, 56, "Radius", 20, 700, "#191F28", 1)
for i, r in enumerate([4, 7, 8, 12, 16, 999]):
    x = 520 + i * 76
    b += f'<rect x="{x}" y="84" width="56" height="56" rx="{min(r,28)}" fill="#F2F4F6"/>' + G(x + 28, 160, str(r), 12, 500, "middle")
b += T(520, 220, "Surface", 20, 700, "#191F28", 1)
b += '<g id="surface/card"><rect x="520.5" y="244.5" width="200" height="88" rx="12" fill="#FBFCFD" stroke="#022047" stroke-opacity="0.05"/>' + G(536, 272, "Card  #FBFCFD, radius 12") + G(536, 292, "테두리 rgba(2,32,71,0.05)") + '</g>'
b += '<g id="surface/highlight"><rect x="744" y="244" width="200" height="88" rx="12" fill="#DE2B39" fill-opacity="0.07"/>' + C(760, 272, "Highlight  급상승", RED, 12, 500) + G(760, 292, "면 색 7%, 테두리 없음") + '</g>'
b += T(40, 440, "Control", 20, 700, "#191F28", 1)
b += '<g id="control/segmented"><rect x="40" y="468" width="216" height="36" rx="8" fill="#022047" fill-opacity="0.05"/><rect x="43" y="471" width="70" height="30" rx="7" fill="#fff" stroke="#0D194A" stroke-opacity="0.06"/>' + T(78, 491, "전체", 13, 600, anchor="middle") + G(148, 491, "진행 중", 13, 600, "middle") + G(218, 491, "보류", 13, 600, "middle") + '</g>'
b += '<g id="control/tab">' + T(300, 490, "실시간 현황", 15, 600) + G(400, 490, "설비 알림", 15, 600) + G(484, 490, "작업 이력", 15, 600) + '<path d="M300 504 H620" stroke="#E5E8EB"/><path d="M300 503 H374" stroke="#1A1F29" stroke-width="2"/></g>'
b += '<g id="control/chip"><rect x="660" y="474" width="50" height="22" rx="4" fill="#DE2B39" fill-opacity="0.08"/>' + C(685, 490, "급상승", RED, 12, 500, "middle") + '<rect x="718" y="474" width="62" height="22" rx="4" fill="#022047" fill-opacity="0.05"/>' + G(749, 490, "설비 알림", 12, 500, "middle") + '<rect x="800" y="470" width="52" height="28" rx="7" fill="#2272EB" fill-opacity="0.1"/>' + C(826, 489, "팔로우", BLUE, 13, 600, "middle") + '<rect x="868" y="470" width="76" height="28" rx="7" fill="#022047" fill-opacity="0.05"/>' + T(906, 489, "의견 남기기", 13, 600, anchor="middle") + '</g>'
open("lines.svg", "w").write(svg(1000, 540, b))

# ---------- feed ----------
def acts(x, y, like, cm):
    s = f'<path d="M{x+8} {y+13.5}C{x+3} {y+10} {x+1} {y+7.5} {x+1} {y+4.8}a3.6 3.6 0 0 1 7-1.2 3.6 3.6 0 0 1 7 1.2c0 2.7-2 5.2-7 8.7z" stroke="#121F33" stroke-opacity="0.47" stroke-width="1.6" stroke-linejoin="round"/>' + T(x + 22, y + 12, str(like), 13, 500, GREY, 0.6)
    x2 = x + 62
    s += f'<path d="M{x2+8} {y+1.5}a6.3 6.3 0 0 1 0 12.6c-1 0-2-.2-2.8-.6l-3 .8.8-2.8A6.3 6.3 0 0 1 {x2+8} {y+1.5}z" stroke="#121F33" stroke-opacity="0.47" stroke-width="1.6" stroke-linejoin="round"/>' + T(x2 + 22, y + 12, str(cm), 13, 500, GREY, 0.6)
    return s
b = T(40, 56, "Feed", 20, 700, "#191F28", 1)
b += '<g id="feed/composer"><rect x="40.5" y="80.5" width="520" height="48" rx="12" fill="#fff" stroke="#E5E8EB"/><circle cx="66" cy="104.5" r="14" fill="#E5E8EB"/>' + G(90, 109, "오늘 라인 상황을 남겨 보세요", 14, 500) + '<rect x="468" y="90" width="82" height="29" rx="7" fill="#022047" fill-opacity="0.05"/>' + T(509, 109, "의견 남기기", 13, 600, anchor="middle") + '</g>'
posts = [("사출 3호기", "설비 알림", RED, "12분 전 · 사출 공정", "금형 온도 이상으로 정지했어요", ["12:14 금형 온도가 기준값 85도를 넘어 자동으로 정지했습니다.", "진행 중이던 LOT-20261127-004는 보류 상태로 바뀌었습니다."], True, 3, 2),
         ("김반장", "작업 완료", BLUE, "38분 전 · 조립 1라인", "LOT-20261127-001 조립을 마쳤어요", ["양품 480개, 불량 20개로 완료했습니다.", "다음 공정인 검사 대기 목록에 올라갔습니다."], False, 5, 0)]
y = 160
for name, chip, ccol, meta, title, body, img, lk, cm in posts:
    b += f'<g id="feed/post"><circle cx="54" cy="{y+14}" r="14" fill="{ccol}" fill-opacity="0.15"/><circle cx="54" cy="{y+14}" r="5" fill="{ccol}"/>' + T(78, y + 12, name)
    cw_ = len(chip) * 11 + 12; cx_ = 78 + len(name) * 12.5 + 6
    b += f'<rect x="{cx_}" y="{y}" width="{cw_}" height="18" rx="4" fill="{ccol}" fill-opacity="0.08"/>' + C(cx_ + cw_ / 2, y + 13, chip, ccol, 11, 600, "middle") + G(78, y + 30, meta)
    b += f'<rect x="508" y="{y}" width="52" height="26" rx="7" fill="#2272EB" fill-opacity="0.1"/>' + C(534, y + 17.5, "팔로우", BLUE, 12, 600, "middle")
    b += T(78, y + 58, title, 16, 600)
    for i, ln in enumerate(body): b += T(78, y + 82 + i * 20, ln, 14, 400)
    yy = y + 82 + len(body) * 20
    if img:
        b += f'<rect x="78" y="{yy}" width="482" height="150" rx="12" fill="#F2F4F6"/>' + G(319, yy + 80, "설비 온도 추이 이미지", 13, 500, "middle"); yy += 166
    b += acts(78, yy + 2, lk, cm) + f'<path d="M40 {yy+38} H560" stroke="#E5E8EB"/></g>'
    y = yy + 62
b += '<g id="feed/ranking">' + T(620, 100, "오늘 설비 생산 순위", 13, 700)
b += '<rect x="620" y="114" width="52" height="28" rx="7" fill="#022047" fill-opacity="0.05"/>' + T(646, 133, "수량", 13, 600, anchor="middle") + G(684, 133, "가동률", 13, 600)
for i, (n_, v) in enumerate([("사출 1호기", "+412개 (11.8%)"), ("조립 1라인", "+375개 (3.9%)"), ("사출 2호기", "+207개 (2.4%)")]):
    ry = 172 + i * 44
    b += T(628, ry + 5, str(i + 1), 13, 600) + f'<circle cx="658" cy="{ry}" r="12" fill="#3182F6" fill-opacity="{0.15+i*0.1}"/>' + T(680, ry - 3, n_, 13, 600) + C(680, ry + 15, v, RED, 12, 500)
b += '</g>'
open("feed.svg", "w").write(svg(900, y + 20, b))
print("ok", y)
