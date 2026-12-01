package com.minimes.inventory.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimes.support.IntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** 재고 인수 테스트, HTTP 요청부터 DB 까지 */
class StockAcceptanceTest extends IntegrationTestSupport {

    @Test
    void 시드_품목_여섯_개의_현재고를_식별자_순서로_조회한다() throws Exception {
        mockMvc.perform(get("/api/v1/stocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(6))
                .andExpect(jsonPath("$.data.items[0].itemCode").value("RAW-RESIN"))
                .andExpect(jsonPath("$.data.items[0].quantity").value(0))
                .andExpect(jsonPath("$.data.items[0].safetyQuantity").value(400))
                .andExpect(jsonPath("$.data.items[3].itemCode").value("FG-WP-GRAY"));
    }

    @Test
    void 입고하면_현재고가_늘고_변동_내역이_최신순으로_보인다() throws Exception {
        receive(RESIN, "{\"quantity\":3000}").andExpect(status().isCreated());
        receive(RESIN, "{\"quantity\":2000}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.quantity").value(5000));

        mockMvc.perform(get("/api/v1/stocks/{itemId}/histories", RESIN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].delta").value(2000))
                .andExpect(jsonPath("$.data.items[0].reason").value("RECEIPT"))
                .andExpect(jsonPath("$.data.items[1].delta").value(3000));
        assertThat(quantityOf(RESIN)).isEqualTo(historySumOf(RESIN)).isEqualTo(5000L);
    }

    @Test
    void 입고가_거부되면_현재고와_변동_내역이_그대로다() throws Exception {
        receive(RESIN, "{\"quantity\":1000}").andExpect(status().isCreated());

        receive(RESIN, "{\"quantity\":0}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_QUANTITY"));
        receive(PAINT_WHITE, "{\"quantity\":10}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("NOT_RECEIVABLE_ITEM"));
        receive(999L, "{\"quantity\":10}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));

        assertThat(quantityOf(RESIN)).isEqualTo(1000L);
        assertThat(historyCountOf(RESIN)).isEqualTo(1L);
        assertThat(quantityOf(PAINT_WHITE)).isZero();
        assertThat(historyCountOf(PAINT_WHITE)).isZero();
    }

    @Test
    void 수량이_없으면_400이고_재고를_바꾸지_않는다() throws Exception {
        receive(RESIN, "{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.details[0].field").value("quantity"));

        assertThat(quantityOf(RESIN)).isZero();
    }

    @Test
    void 없는_경로는_봉투에_담긴_404를_내려준다() throws Exception {
        mockMvc.perform(get("/api/v1/unknown"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    private ResultActions receive(Long itemId, String body) throws Exception {
        return mockMvc.perform(post("/api/v1/stocks/{itemId}/receipts", itemId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
