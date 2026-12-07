package com.minimes.core.exception.code;

/** 에러 코드 계약, 이름이 응답의 code 가 된다 */
public interface ErrorCode {

    String name();

    ErrorType getType();

    String getMessage();
}
