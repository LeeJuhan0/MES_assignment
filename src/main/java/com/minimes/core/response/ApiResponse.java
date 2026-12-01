package com.minimes.core.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.minimes.core.trace.TraceIdFilter;

/** 공통 응답 봉투, traceId 와 data 또는 error */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(String traceId, T data, ErrorBody error) {

    /** 성공 응답 생성 */
    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(TraceIdFilter.currentTraceId(), data, null);
    }

    /** 실패 응답 생성 */
    public static ApiResponse<Void> fail(ErrorBody error) {
        return new ApiResponse<>(TraceIdFilter.currentTraceId(), null, error);
    }
}
