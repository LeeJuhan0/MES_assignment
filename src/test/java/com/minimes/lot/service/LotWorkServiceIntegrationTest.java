package com.minimes.lot.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.inventory.service.StockService;
import com.minimes.lot.dto.request.LotStartRequest;
import com.minimes.support.IntegrationTestSupport;
import com.minimes.workorder.dto.request.WorkOrderCreateRequest;
import com.minimes.workorder.service.WorkOrderIssueService;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** LOT 동시성 통합 테스트, 실제 PostgreSQL 사용 */
class LotWorkServiceIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private LotWorkService lotWorkService;

    @Autowired
    private StockService stockService;

    @Autowired
    private WorkOrderIssueService workOrderIssueService;

    @Test
    void 같은_LOT_을_동시에_시작하면_한_번만_성공하고_자재도_한_번만_차감한다() {
        stockService.receive(RESIN, new StockReceiptRequest(1000L, null));
        stockService.receive(TIO2, new StockReceiptRequest(1000L, null));
        stockService.receive(5L, new StockReceiptRequest(100L, null));
        workOrderIssueService.create(new WorkOrderCreateRequest(PAINT_WHITE, 500, LocalDate.of(2026, 12, 31), "김생산"));

        List<String> results = runConcurrently(8, i -> lotWorkService.start(1L, new LotStartRequest(1L, "이작업")));

        assertThat(results).filteredOn("OK"::equals).hasSize(1);
        assertThat(results)
                .filteredOn(result -> !"OK".equals(result))
                .allMatch(result -> result.equals("LOT_CONFLICT") || result.equals("INVALID_LOT_TRANSITION"));
        assertThat(quantityOf(RESIN)).isEqualTo(800L);
        assertThat(historyCountOf(RESIN)).isEqualTo(2L);
    }

    @Test
    void 여러_LOT_을_동시에_시작해도_재고가_음수가_되지_않고_원료_LOT_잔량과_맞는다() {
        stockService.receive(RESIN, new StockReceiptRequest(300L, null));
        stockService.receive(RESIN, new StockReceiptRequest(400L, null));
        stockService.receive(TIO2, new StockReceiptRequest(5000L, null));
        stockService.receive(5L, new StockReceiptRequest(500L, null));
        workOrderIssueService.create(new WorkOrderCreateRequest(PAINT_WHITE, 3000, LocalDate.of(2026, 12, 31), "김생산"));

        List<String> results =
                runConcurrently(6, i -> lotWorkService.start((long) i + 1, new LotStartRequest(1L, "이작업")));

        assertThat(results).filteredOn("OK"::equals).hasSize(3);
        assertThat(results).filteredOn("INSUFFICIENT_STOCK"::equals).hasSize(3);
        assertThat(quantityOf(RESIN)).isEqualTo(100L);
        assertThat(jdbcTemplate.queryForObject(
                        "SELECT sum(remaining_quantity) FROM material_lot WHERE item_id = 1", Long.class))
                .isEqualTo(100L);
        assertThat(jdbcTemplate.queryForObject(
                        "SELECT sum(i.quantity) FROM lot_material_input i JOIN material_lot m ON m.id ="
                                + " i.material_lot_id WHERE m.item_id = 1",
                        Long.class))
                .isEqualTo(600L);
    }

    private List<String> runConcurrently(int count, java.util.function.IntConsumer job) {
        try (ExecutorService executor = Executors.newFixedThreadPool(count)) {
            List<CompletableFuture<String>> jobs = IntStream.range(0, count)
                    .mapToObj(i -> CompletableFuture.supplyAsync(() -> codeOf(() -> job.accept(i)), executor))
                    .toList();
            return jobs.stream().map(CompletableFuture::join).toList();
        }
    }

    private String codeOf(Runnable job) {
        try {
            job.run();
            return "OK";
        } catch (ClientErrorException e) {
            return e.getErrorCode().name();
        }
    }
}
