package com.minimes.core.trace;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** 요청마다 traceId 부여, 응답 헤더와 요청 로그에 기록 */
@Slf4j
@Component
public class TraceIdFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-Trace-Id";
    private static final String MDC_KEY = "traceId";
    private static final String API_PREFIX = "/api/";

    /** 현재 요청의 traceId 조회 */
    public static String currentTraceId() {
        return MDC.get(MDC_KEY);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long startedAt = System.currentTimeMillis();
        MDC.put(MDC_KEY, resolveTraceId(request));
        response.setHeader(HEADER, currentTraceId());
        try {
            chain.doFilter(request, response);
        } finally {
            logRequest(request, response, System.currentTimeMillis() - startedAt);
            MDC.remove(MDC_KEY);
        }
    }

    /** 요청 헤더 값 사용, 없으면 새로 생성 */
    private String resolveTraceId(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (header == null || header.isBlank()) {
            return UUID.randomUUID().toString().substring(0, 8);
        }
        return header;
    }

    /** API 요청의 메서드, 경로, 상태, 소요 시간 기록 */
    private void logRequest(HttpServletRequest request, HttpServletResponse response, long elapsedMs) {
        if (!request.getRequestURI().startsWith(API_PREFIX)) {
            return;
        }
        log.info("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs);
    }
}
