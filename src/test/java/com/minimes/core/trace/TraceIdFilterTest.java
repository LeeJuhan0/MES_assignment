package com.minimes.core.trace;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** traceId 필터 단위 테스트 */
@ExtendWith(OutputCaptureExtension.class)
class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @Test
    void 헤더가_있으면_그_값을_요청_처리_중에_쓰고_응답에_돌려준다() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/stocks");
        request.addHeader("X-Trace-Id", "trace-1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> seen = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> seen.set(TraceIdFilter.currentTraceId()));

        assertThat(seen.get()).isEqualTo("trace-1");
        assertThat(response.getHeader("X-Trace-Id")).isEqualTo("trace-1");
    }

    @Test
    void 헤더가_없으면_새로_만들고_요청이_끝나면_지운다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(new MockHttpServletRequest("GET", "/api/v1/stocks"), response, (req, res) -> {});

        assertThat(response.getHeader("X-Trace-Id")).hasSize(8);
        assertThat(TraceIdFilter.currentTraceId()).isNull();
    }

    @Test
    void API_요청만_메서드와_경로와_상태를_로그로_남긴다(CapturedOutput output) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        response.setStatus(201);

        filter.doFilter(new MockHttpServletRequest("POST", "/api/v1/stocks/1/receipts"), response, (req, res) -> {});
        filter.doFilter(
                new MockHttpServletRequest("GET", "/assets/index.js"), new MockHttpServletResponse(), (req, res) -> {});

        assertThat(output.getOut()).contains("POST /api/v1/stocks/1/receipts 201");
        assertThat(output.getOut()).doesNotContain("/assets/index.js");
    }
}
