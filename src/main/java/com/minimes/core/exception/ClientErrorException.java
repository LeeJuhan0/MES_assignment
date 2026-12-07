package com.minimes.core.exception;

import com.minimes.core.exception.code.ClientErrorCode;
import java.util.List;

/** 요청이나 현재 상태가 원인인 예외, 4xx 로 응답 */
public class ClientErrorException extends MesException {

    public ClientErrorException(ClientErrorCode errorCode) {
        this(errorCode, List.of());
    }

    public ClientErrorException(ClientErrorCode errorCode, List<Object> details) {
        super(errorCode, details, null);
    }
}
