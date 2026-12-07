package com.minimes.core.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 서버 쪽 원인의 에러 코드, 5xx 로 응답 */
@Getter
@RequiredArgsConstructor
public enum ServerErrorCode implements ErrorCode {
    INTERNAL_ERROR(ErrorType.INTERNAL, "서버에서 오류가 발생했습니다.");

    private final ErrorType type;
    private final String message;
}
