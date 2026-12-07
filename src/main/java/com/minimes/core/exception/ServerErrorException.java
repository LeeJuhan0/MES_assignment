package com.minimes.core.exception;

import com.minimes.core.exception.code.ServerErrorCode;
import java.util.List;

/** 서버나 외부 연동이 원인인 예외, 5xx 로 응답하고 원인 예외를 로그에 남긴다 */
public class ServerErrorException extends MesException {

    public ServerErrorException(ServerErrorCode errorCode) {
        this(errorCode, null);
    }

    public ServerErrorException(ServerErrorCode errorCode, Throwable cause) {
        super(errorCode, List.of(), cause);
    }
}
