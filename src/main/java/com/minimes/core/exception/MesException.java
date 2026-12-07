package com.minimes.core.exception;

import com.minimes.core.exception.code.ErrorCode;
import java.util.List;
import lombok.Getter;

/** 실패 응답으로 바뀌는 예외의 부모, 에러 코드와 상세 보유 */
@Getter
public abstract class MesException extends RuntimeException {

    private final ErrorCode errorCode;
    private final List<Object> details;

    protected MesException(ErrorCode errorCode, List<Object> details, Throwable cause) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
        this.details = details;
    }
}
