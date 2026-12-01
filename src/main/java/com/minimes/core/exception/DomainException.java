package com.minimes.core.exception;

import java.util.List;
import lombok.Getter;

/** 도메인과 서비스가 던지는 예외, 에러 코드와 상세 보유 */
@Getter
public class DomainException extends RuntimeException {

    private final ErrorCode errorCode;
    private final List<Object> details;

    public DomainException(ErrorCode errorCode) {
        this(errorCode, List.of());
    }

    public DomainException(ErrorCode errorCode, List<Object> details) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
        this.details = details;
    }
}
