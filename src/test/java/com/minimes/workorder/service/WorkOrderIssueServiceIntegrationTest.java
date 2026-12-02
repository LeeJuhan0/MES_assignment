package com.minimes.workorder.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.minimes.support.IntegrationTestSupport;
import com.minimes.workorder.dto.request.WorkOrderCreateRequest;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** 작업지시 동시성 통합 테스트, 실제 PostgreSQL 사용 */
class WorkOrderIssueServiceIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private WorkOrderIssueService workOrderIssueService;

    @Test
    void 동시에_발행해도_번호가_겹치지_않고_모두_성공한다() {
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            List<CompletableFuture<Void>> jobs = IntStream.range(0, 20)
                    .mapToObj(i -> CompletableFuture.runAsync(
                            () -> workOrderIssueService.create(
                                    new WorkOrderCreateRequest(PAINT_WHITE, 1000, LocalDate.of(2026, 12, 31), "김작업")),
                            executor))
                    .toList();
            jobs.forEach(CompletableFuture::join);
        }

        assertThat(jdbcTemplate.queryForObject("SELECT count(DISTINCT order_number) FROM work_order", Long.class))
                .isEqualTo(20L);
        assertThat(jdbcTemplate.queryForObject("SELECT count(DISTINCT lot_number) FROM lot", Long.class))
                .isEqualTo(40L);
    }
}
