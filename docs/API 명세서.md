# API 명세서

작성일 20261201, 대상은 1차 범위인 연결 순서 1 부터 4 까지다.

응답 필드는 `frontend/src/api/types.ts` 의 타입과 같다. 테이블은 `erd.dbml` 을 따른다. 설비 쪽 프로그램의 Modbus TCP 와 MQTT 는 `설비 통신 명세서.md` 에 있다.

## 공통

| 항목 | 값 |
|---|---|
| 기본 경로 | `/api/v1` |
| 형식 | JSON, UTF-8 |
| 필드 이름 | camelCase |
| 시각 | UTC ISO 문자열, `2026-12-01T05:30:00Z` |
| 날짜 | `2026-12-18` |
| 인증 | 1차에는 없다. 작업자 이름은 요청 본문의 `workerName` 으로 보낸다 |
| 추적 | 요청 헤더 `X-Trace-Id` 를 쓰고 없으면 서버가 만든다 |

### 응답 봉투

| 경우 | 형식 |
|---|---|
| 성공 단건 | `{traceId, data}` |
| 성공 목록 | `{traceId, data: {items, page: {hasNext, nextCursor}}}` |
| 실패 | `{traceId, error: {code, message, details}}` |

```json
{
  "traceId": "7f3a2c1e",
  "error": {
    "code": "INSUFFICIENT_STOCK",
    "message": "플라스틱 원료 재고가 부족합니다. 필요 5,000g, 현재 0g",
    "details": [{ "itemId": 1, "itemName": "플라스틱 원료", "unit": "g", "required": 5000, "available": 0 }]
  }
}
```

1. 1차의 목록은 전체를 한 번에 내려준다. `hasNext` 는 `false`, `nextCursor` 는 `null` 이다.
2. 재고 변동 내역만 최근 50건으로 자른다.
3. `message` 는 화면에 그대로 보여 줄 수 있는 한국어 문장이다.

### 공통 오류

| 상태 | code | 경우 |
|---|---|---|
| 400 | `VALIDATION_FAILED` | 필수값 누락, 형식 오류. `details` 에 `{field, reason}` |
| 404 | `NOT_FOUND` | 없는 경로 |
| 500 | `INTERNAL_ERROR` | 처리하지 못한 오류 |

## API 목록

| 순서 | 메서드 | 경로 | 동작 |
|---|---|---|---|
| 1 | GET | `/stocks` | 현재고 목록 |
| 1 | GET | `/stocks/{itemId}/histories` | 재고 변동 내역 |
| 1 | POST | `/stocks/{itemId}/receipts` | 자재 입고 |
| 2 | GET | `/items` | 품목 목록 |
| 2 | GET | `/work-orders` | 작업지시 목록과 진행률 |
| 2 | GET | `/work-orders/material-check` | 발행 전 자재 부족 확인 |
| 2 | POST | `/work-orders` | 작업지시 발행 |
| 2 | POST | `/work-orders/{id}/cancel` | 작업지시 발행 취소 |
| 3 | GET | `/processes` | 공정 목록 |
| 3 | GET | `/equipments` | 설비 목록 |
| 3 | GET | `/lots` | 공정별 LOT 목록 |
| 3 | GET | `/lots/counts` | 공정별 LOT 수 |
| 3 | POST | `/lots/{id}/start` | 작업 시작 |
| 3 | POST | `/lots/{id}/complete` | 작업 완료 |
| 4 | GET | `/lots/numbers` | LOT 번호 목록 |
| 4 | GET | `/lots/trace` | LOT 번호로 이력 조회 |
| 공통 | POST | `/demo/reset` | 시연 데이터 초기화 |

## 재고

### GET /stocks

품목별 현재고를 품목 식별자 순서로 내려준다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `itemId` | number | 품목 식별자 |
| `itemCode` | string | 품목 코드 |
| `itemName` | string | 품목 이름 |
| `type` | string | `RAW`, `PRODUCT` |
| `unit` | string | `g`, `개` |
| `quantity` | number | 현재고 |
| `safetyQuantity` | number | 안전재고. 0 이면 관리하지 않음 |

```json
{
  "traceId": "7f3a2c1e",
  "data": {
    "items": [
      { "itemId": 1, "itemCode": "RAW-RESIN", "itemName": "플라스틱 원료", "type": "RAW", "unit": "g", "quantity": 10000, "safetyQuantity": 3000 }
    ],
    "page": { "hasNext": false, "nextCursor": null }
  }
}
```

### GET /stocks/{itemId}/histories

품목 하나의 변동 내역을 최근 순으로 50건 내려준다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 변동 식별자 |
| `itemId` | number | 품목 식별자 |
| `delta` | number | 증감량. 입고는 양수, 차감은 음수 |
| `reason` | string | `RECEIPT`, `CONSUME`, `PRODUCE` |
| `lotNumber` | string, null | 관련 LOT 번호. 입고는 `null` |
| `occurredAt` | string | 발생 시각 |

| 상태 | code | 경우 |
|---|---|---|
| 404 | `ITEM_NOT_FOUND` | 없는 품목 |

### POST /stocks/{itemId}/receipts

자재를 입고한다. 현재고 증가와 변동 내역 추가가 한 트랜잭션이다.

| 요청 필드 | 타입 | 필수 | 제약 |
|---|---|---|---|
| `quantity` | number | 예 | 1 이상의 정수 |
| `expiresOn` | string | 아니오 | 원료 LOT 의 사용 기한, 날짜 |

```json
{ "quantity": 5000 }
```

응답은 갱신된 재고 한 건이고 형태는 `GET /stocks` 의 항목과 같다. 상태 코드는 201 이다.

| 상태 | code | 경우 |
|---|---|---|
| 400 | `INVALID_QUANTITY` | 수량이 1 미만이거나 정수가 아님 |
| 400 | `NOT_RECEIVABLE_ITEM` | 자재가 아닌 품목 |
| 404 | `ITEM_NOT_FOUND` | 없는 품목 |

## 기준정보

화면의 선택 상자에 쓰는 조회 전용 API 다. 등록과 수정은 없다.

### GET /items

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 품목 식별자 |
| `code` | string | 품목 코드 |
| `name` | string | 품목 이름 |
| `type` | string | `RAW`, `PRODUCT` |
| `unit` | string | 단위 |
| `lotSize` | number, null | LOT 하나의 수량. 자재는 `null` |

### GET /processes

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 공정 식별자 |
| `code` | string | 공정 코드 |
| `name` | string | 공정 이름 |
| `sequence` | number | 공정 순서, 1 부터 |

### GET /equipments

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 설비 식별자 |
| `name` | string | 설비 이름 |
| `processId` | number | 설비가 속한 공정 |

## 작업지시

### GET /work-orders

작업지시를 최근 발행 순으로 내려준다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 작업지시 식별자 |
| `orderNumber` | string | `WO-yyyyMMdd-nnn`, 일련번호는 날짜가 바뀌어도 이어짐 |
| `itemName` | string | 품목 이름 |
| `quantity` | number | 지시 수량 |
| `dueDate` | string | 납기 |
| `createdAt` | string | 발행 시각 |
| `lotCount` | number | LOT 수 |
| `completedLotCount` | number | 끝난 LOT 수, 완료와 폐기 |
| `goodQuantity` | number | 완료한 LOT 의 양품 수 합계 |
| `progress` | number | 진행률, 0 부터 100 |
| `cancelled` | boolean | 발행을 취소했는지 |

진행률은 LOT 마다 끝낸 공정 수를 세고 진행 중인 공정은 0.5 로 쳐서, 전체 공정 수로 나눈 값이다.

### GET /work-orders/material-check

발행하려는 수량에 필요한 자재와 현재고를 비교한다. 재고를 바꾸지 않는다. 같은 자재를 여러 공정에서 쓰면 합쳐서 자재 식별자 순서로 내려준다.

| 쿼리 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `itemId` | number | 예 | 완제품 식별자 |
| `quantity` | number | 예 | 1 이상의 정수 |

| 필드 | 타입 | 설명 |
|---|---|---|
| `itemId` | number | 자재 식별자 |
| `itemName` | string | 자재 이름 |
| `unit` | string | 단위 |
| `required` | number | 필요 수량 |
| `available` | number | 현재고 |
| `shortage` | number | 부족 수량. 충분하면 0 |

| 상태 | code | 경우 |
|---|---|---|
| 400 | `INVALID_QUANTITY` | 수량이 1 미만이거나 정수가 아님 |
| 404 | `ITEM_NOT_FOUND` | 없는 품목이거나 완제품이 아님 |

### POST /work-orders/{id}/cancel

작업지시 발행을 취소한다. 모든 LOT 이 첫 공정 대기일 때만 되고, LOT 을 지우지 않고 `CANCELLED` 상태로 바꾸며 LOT 마다 `CANCEL` 이력을 남긴다.

| 요청 필드 | 타입 | 필수 | 제약 |
|---|---|---|---|
| `workerName` | string | 예 | 1자 이상 50자 이하 |

응답은 취소한 작업지시 한 건이고 형태는 `GET /work-orders` 의 항목과 같다. 상태 코드는 200 이다.

1. 한 번이라도 시작한 LOT 이 있으면 원료를 이미 썼으므로 전체를 취소하지 않는다.
2. 취소한 LOT 은 작업 화면 목록과 공정별 LOT 수에서 빠지고, LOT 이력 조회에는 남는다.

| 상태 | code | 경우 |
|---|---|---|
| 400 | `VALIDATION_FAILED` | 작업자 이름이 비었거나 50자 초과 |
| 404 | `WORK_ORDER_NOT_FOUND` | 없는 작업지시 |
| 409 | `INVALID_LOT_TRANSITION` | 시작한 LOT 이 있거나 이미 취소함 |
| 409 | `LOT_CONFLICT` | 취소하는 사이에 다른 요청이 LOT 을 시작함 |

### POST /work-orders

작업지시를 발행한다. 수량을 품목의 LOT 크기로 나눠 LOT 을 만들고, LOT 마다 `CREATE` 이력을 남긴다.

| 요청 필드 | 타입 | 필수 | 제약 |
|---|---|---|---|
| `itemId` | number | 예 | 완제품 |
| `quantity` | number | 예 | 1 이상 100,000 이하의 정수. 범위를 벗어나면 `INVALID_QUANTITY` |
| `dueDate` | string | 예 | 날짜 |
| `workerName` | string | 예 | 1자 이상 50자 이하 |

```json
{ "itemId": 3, "quantity": 1000, "dueDate": "2026-12-18", "workerName": "김생산" }
```

응답은 만든 작업지시 한 건이고 형태는 `GET /work-orders` 의 항목과 같다. 상태 코드는 201 이다.

1. 자재가 부족해도 발행은 된다. 부족은 작업 시작 때 막는다.
2. 마지막 LOT 은 남은 수량만큼만 만든다.

| 상태 | code | 경우 |
|---|---|---|
| 400 | `INVALID_QUANTITY` | 수량이 1 미만이거나 100,000 초과 |
| 400 | `VALIDATION_FAILED` | 수량이 정수가 아님, 납기가 없거나 날짜 형식이 아님, 작업자 이름이 비었거나 50자 초과 |
| 404 | `ITEM_NOT_FOUND` | 없는 품목이거나 완제품이 아님 |

## LOT

### LOT 응답

LOT 을 내려주는 API 는 모두 이 형태를 쓴다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | LOT 식별자 |
| `lotNumber` | string | `LOT-yyyyMMdd-nnn`, 일련번호는 날짜가 바뀌어도 이어짐 |
| `workOrderNumber` | string | 작업지시 번호 |
| `itemName` | string | 품목 이름 |
| `unit` | string | 품목 단위 |
| `quantity` | number | 현재 수량 |
| `processId` | number, null | 현재 공정. 완료한 LOT 은 `null` |
| `processCode` | string, null | 현재 공정 코드. 완료한 LOT 은 `null` |
| `processName` | string | 현재 공정 이름. 완료한 LOT 은 `완료` |
| `status` | string | `WAITING`, `IN_PROGRESS`, `COMPLETED`, `SCRAPPED`, `CANCELLED` |
| `equipmentName` | string, null | 작업 중인 설비 |
| `startedAt` | string, null | 현재 공정 시작 시각 |

### GET /lots

공정 하나에 있는 대기와 진행 중 LOT 을 내려준다. 완료한 LOT 은 빠진다.

| 쿼리 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `processId` | number | 예 | 공정 식별자 |

### GET /lots/counts

공정 탭에 표시할 LOT 수다. 완료한 LOT 은 세지 않는다.

| 필드 | 타입 | 설명 |
|---|---|---|
| `processId` | number | 공정 식별자 |
| `count` | number | 대기와 진행 중 LOT 수 |

### POST /lots/{id}/start

작업을 시작한다. 자재 차감, 변동 내역 추가, LOT 전이, 이력 추가가 한 트랜잭션이다.

| 요청 필드 | 타입 | 필수 | 제약 |
|---|---|---|---|
| `equipmentId` | number | 예 | LOT 의 현재 공정에 속한 설비 |
| `workerName` | string | 예 | 1자 이상 50자 이하 |

```json
{ "equipmentId": 1, "workerName": "이작업" }
```

응답은 바뀐 LOT 한 건이다.

1. 그 공정의 소요 자재를 품목 식별자 오름차순으로 차감한다. 필요 수량은 소요량에 LOT 수량을 곱해 올림한다.
4. 차감은 품목의 선택 순서를 따른다. 입고 순 품목은 먼저 입고한 원료 LOT 부터, 사용 기한 순 품목은 기한이 먼저 끝나는 것부터 쓰고, 어느 원료 LOT 을 얼마나 썼는지 투입 기록으로 남긴다.
2. 하나라도 부족하면 아무것도 바꾸지 않고 거부한다.
3. 같은 LOT 을 동시에 시작하면 한쪽만 성공한다.

| 상태 | code | 경우 |
|---|---|---|
| 400 | `EQUIPMENT_MISMATCH` | 설비가 없거나 이 공정의 설비가 아님 |
| 404 | `LOT_NOT_FOUND` | 없는 LOT |
| 409 | `INVALID_LOT_TRANSITION` | 대기 상태가 아님 |
| 409 | `INSUFFICIENT_STOCK` | 자재 부족. `details` 에 `{itemId, itemName, unit, required, available}` |
| 409 | `LOT_CONFLICT` | 다른 요청이 먼저 이 LOT 을 바꿈 |

### POST /lots/{id}/complete

작업을 완료한다. 마지막 공정이면 완제품 재고가 양품 수만큼 늘어난다.

| 요청 필드 | 타입 | 필수 | 제약 |
|---|---|---|---|
| `goodQuantity` | number | 예 | 0 이상의 정수 |
| `defectQuantity` | number | 예 | 0 이상의 정수 |
| `workerName` | string | 예 | 1자 이상 50자 이하 |
| `viscosity` | number | 검사 공정만 | 점도, 0 이상, 소수 1자리 |
| `colorDifference` | number | 검사 공정만 | 색차, 0 이상, 소수 2자리 |

```json
{ "goodQuantity": 480, "defectQuantity": 20, "workerName": "이작업" }
```

응답은 바뀐 LOT 한 건이다.

1. 양품과 불량의 합은 LOT 의 현재 수량과 같아야 한다.
2. LOT 의 수량은 양품 수로 바뀌고 다음 공정의 대기가 된다.
3. 마지막 공정이면 LOT 은 완료가 되고 완제품 입고가 같은 트랜잭션에서 기록된다.
4. 검사 공정은 측정값을 품목의 품질 기준과 비교해 검사 기록을 남긴다. 불합격이면 다음 공정이 아니라 조색 공정의 대기로 돌아간다.
5. 양품이 0 이면 LOT 은 그 공정에서 `SCRAPPED` 가 되고 다음 공정으로 가지 않는다. 작업 화면 목록에서 빠지고 작업지시 진행률에서는 끝난 LOT 으로 센다.

| 상태 | code | 경우 |
|---|---|---|
| 400 | `INVALID_QUANTITY` | 음수이거나 정수가 아님 |
| 400 | `QUANTITY_MISMATCH` | 양품과 불량의 합이 현재 수량과 다름 |
| 400 | `INSPECTION_VALUE_REQUIRED` | 검사 공정인데 점도나 색차가 없음 |
| 404 | `LOT_NOT_FOUND` | 없는 LOT |
| 409 | `INVALID_LOT_TRANSITION` | 진행 중 상태가 아님 |
| 409 | `LOT_CONFLICT` | 다른 요청이 먼저 이 LOT 을 바꿈 |

## LOT 이력

### GET /lots/numbers

검색 상자에 보여 줄 LOT 번호를 최근 생성 순으로 내려준다. 항목은 문자열이다.

### GET /lots/trace

LOT 번호로 LOT 과 전체 이력을 내려준다. 목록이 아니라 단건 응답이다.

| 쿼리 | 타입 | 필수 | 설명 |
|---|---|---|---|
| `lotNumber` | string | 예 | 앞뒤 공백을 없애고 대문자로 바꿔 찾는다 |

| 필드 | 타입 | 설명 |
|---|---|---|
| `lot` | object | LOT 응답 |
| `histories` | array | 이력, 발생 순서 |
| `materialInputs` | array | 투입한 원료 LOT, 투입 순서. `{id, materialLotNumber, itemName, unit, quantity, processName, occurredAt}` |
| `inspections` | array | 검사 기록, 검사 순서. `{id, viscosity, colorDifference, result, workerName, inspectedAt}`, `result` 는 `PASS`, `FAIL` |

| `histories` 필드 | 타입 | 설명 |
|---|---|---|
| `id` | number | 이력 식별자 |
| `lotNumber` | string | LOT 번호 |
| `processName` | string | 공정 이름 |
| `equipmentName` | string, null | 설비 이름. `CREATE` 는 `null` |
| `workerName` | string | 작업자 이름 |
| `action` | string | `CREATE`, `START`, `COMPLETE`, `CANCEL` |
| `goodQuantity` | number, null | `COMPLETE` 만 |
| `defectQuantity` | number, null | `COMPLETE` 만 |
| `occurredAt` | string | 발생 시각 |

| 상태 | code | 경우 |
|---|---|---|
| 404 | `LOT_NOT_FOUND` | 없는 LOT 번호 |

## 시연

### POST /demo/reset

작업지시, LOT, 이력, 원료 LOT, 재고 변동 내역을 지우고 원료 재고를 초기 입고로 되돌린다. 기준정보는 그대로 둔다.

1. 요청 본문은 없다. 응답은 204 다.
2. `mes.demo.enabled` 설정이 꺼져 있으면 404 를 내려준다. 기본값은 꺼짐이고 환경 변수 `MES_DEMO_ENABLED=true` 로 켠다. `compose.yaml` 의 로컬 실행에서는 켜져 있다.

## 이후 단계

연결 순서 5 이후의 API 다. 상세는 연결할 때 작성한다.

| 순서 | 메서드 | 경로 | 동작 |
|---|---|---|---|
| 5 | GET | `/equipments/statuses` | 설비별 현재 상태와 측정값 추이 |
| 6 | GET | `/notifications` | 알림 목록 |
| 6 | POST | `/notifications/{id}/read` | 알림 읽음 처리 |
| 6 | POST | `/notifications/read-all` | 전체 읽음 처리 |
| 6 | GET | `/notifications/stream` | 새 알림 SSE |
| 7 | GET | `/dashboard` | 오늘 생산, 불량률, 가동률 |
| 7 | GET | `/reports` | 기간별 실적, `period` 쿼리 |
| 8 | POST | `/assistant/questions` | 질문과 답변 |
| 9 | POST | `/auth/login` | 로그인 |
