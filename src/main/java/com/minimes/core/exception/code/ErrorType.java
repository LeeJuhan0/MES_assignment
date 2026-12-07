package com.minimes.core.exception.code;

/** 에러의 종류, 전역 핸들러가 HTTP 상태로 바꾼다 */
public enum ErrorType {
    INVALID_INPUT,
    NOT_FOUND,
    CONFLICT,
    INTERNAL
}
