package com.minimes.core.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 에러 코드 정의, 이름이 응답의 code 가 된다 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    VALIDATION_FAILED(ErrorType.INVALID_INPUT, "요청 값이 올바르지 않습니다."),
    INVALID_QUANTITY(ErrorType.INVALID_INPUT, "수량이 올바르지 않습니다."),
    QUANTITY_MISMATCH(ErrorType.INVALID_INPUT, "양품과 불량의 합이 투입 수량과 같아야 합니다."),
    NOT_RECEIVABLE_ITEM(ErrorType.INVALID_INPUT, "자재만 입고할 수 있습니다."),
    EQUIPMENT_MISMATCH(ErrorType.INVALID_INPUT, "이 공정의 설비를 선택해야 합니다."),
    INSPECTION_VALUE_REQUIRED(ErrorType.INVALID_INPUT, "검사 공정은 점도와 색차를 입력해야 합니다."),

    NOT_FOUND(ErrorType.NOT_FOUND, "경로를 찾을 수 없습니다."),
    ITEM_NOT_FOUND(ErrorType.NOT_FOUND, "품목을 찾을 수 없습니다."),
    STOCK_NOT_FOUND(ErrorType.NOT_FOUND, "재고를 찾을 수 없습니다."),
    QUALITY_SPEC_NOT_FOUND(ErrorType.NOT_FOUND, "품질 기준을 찾을 수 없습니다."),
    LOT_NOT_FOUND(ErrorType.NOT_FOUND, "LOT을 찾을 수 없습니다."),
    WORK_ORDER_NOT_FOUND(ErrorType.NOT_FOUND, "작업지시를 찾을 수 없습니다."),

    INVALID_LOT_TRANSITION(ErrorType.CONFLICT, "지금 상태의 LOT에는 할 수 없는 작업입니다."),
    INSUFFICIENT_STOCK(ErrorType.CONFLICT, "재고가 부족합니다."),
    LOT_CONFLICT(ErrorType.CONFLICT, "다른 요청이 먼저 이 LOT을 바꿨습니다. 다시 조회해 주세요."),

    INTERNAL_ERROR(ErrorType.INTERNAL, "서버에서 오류가 발생했습니다.");

    private final ErrorType type;
    private final String message;
}
