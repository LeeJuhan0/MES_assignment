package com.minimes.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.support.IntegrationTestSupport;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** 재고 동시성 통합 테스트, 실제 PostgreSQL 사용 */
class StockServiceIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private StockService stockService;

    @Test
    void 동시에_입고해도_현재고와_변동_이력_합계가_같다() {
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            List<CompletableFuture<Void>> jobs = IntStream.range(0, 40)
                    .mapToObj(i -> CompletableFuture.runAsync(
                            () -> stockService.receive(TIO2, new StockReceiptRequest(10L, null)), executor))
                    .toList();
            jobs.forEach(CompletableFuture::join);
        }

        assertThat(quantityOf(TIO2)).isEqualTo(400L);
        assertThat(historySumOf(TIO2)).isEqualTo(400L);
        assertThat(historyCountOf(TIO2)).isEqualTo(40L);
    }
}
