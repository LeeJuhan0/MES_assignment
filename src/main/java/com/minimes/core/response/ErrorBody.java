package com.minimes.core.response;

import java.util.List;

/** 실패 응답 본문, 코드와 메시지와 상세 */
public record ErrorBody(String code, String message, List<Object> details) {

    /** 상세 없는 실패 본문 생성 */
    public static ErrorBody of(String code, String message) {
        return new ErrorBody(code, message, List.of());
    }
}
