#!/usr/bin/env python3
"""시연 데이터 채우기, 초기화 후 실제 API 호출로 입고부터 검사까지 진행"""
import json
import sys
import urllib.request

BASE = (sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080") + "/api/v1"
EQUIPMENT = {1: 1, 2: 2, 5: 4, 3: 5, 4: 6}
RESIN, TIO2, WHITE, GRAY, DISPERSANT = 1, 2, 3, 4, 5


def post(path, body=None):
    """POST 호출 후 data 반환"""
    request = urllib.request.Request(
        BASE + path, json.dumps(body or {}).encode(), {"Content-Type": "application/json"}, method="POST")
    with urllib.request.urlopen(request) as response:
        text = response.read()
    return json.loads(text)["data"] if text else None


def work(lot_id, process_id, worker, defect=0, **inspection):
    """LOT 을 현재 공정에서 시작하고 완료, 완료 후의 LOT 반환"""
    lot = post(f"/lots/{lot_id}/start", {"equipmentId": EQUIPMENT[process_id], "workerName": worker})
    return post(f"/lots/{lot_id}/complete", {
        "goodQuantity": lot["quantity"] - defect, "defectQuantity": defect, "workerName": worker, **inspection})


post("/demo/reset")
post(f"/stocks/{RESIN}/receipts", {"quantity": 500, "expiresOn": "2027-03-31"})
post(f"/stocks/{RESIN}/receipts", {"quantity": 500, "expiresOn": "2027-01-15"})
post(f"/stocks/{DISPERSANT}/receipts", {"quantity": 50, "expiresOn": "2027-02-28"})
post(f"/stocks/{TIO2}/receipts", {"quantity": 1000})

order = lambda item, quantity, due: post(
    "/work-orders", {"itemId": item, "quantity": quantity, "dueDate": due, "workerName": "김생산"})
order(WHITE, 1000, "2026-12-18")  # LOT 1, 2
order(GRAY, 800, "2026-12-20")    # LOT 3, 4
cancelled = order(WHITE, 500, "2026-12-22")  # LOT 5
order(GRAY, 400, "2026-12-24")    # LOT 6

# LOT 1: 전 공정 완료, 완제품 입고
work(1, 1, "이계량")
work(1, 2, "박분산", defect=5)
work(1, 5, "최조색")
work(1, 3, "정검사", viscosity=100.0, colorDifference=0.4)
work(1, 4, "한충전", defect=5)

# LOT 2: 검사 불합격으로 조색 복귀
work(2, 1, "이계량")
work(2, 2, "박분산")
work(2, 5, "최조색")
work(2, 3, "정검사", viscosity=108.0, colorDifference=0.6)

# LOT 3: 계량 진행 중, LOT 4·6 은 대기
post("/lots/3/start", {"equipmentId": EQUIPMENT[1], "workerName": "이계량"})

post(f"/work-orders/{cancelled['id']}/cancel", {"workerName": "김생산"})
print("시연 데이터를 넣었습니다")
