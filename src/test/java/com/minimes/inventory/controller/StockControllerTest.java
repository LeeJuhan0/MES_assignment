package com.minimes.inventory.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.inventory.domain.StockFixture;
import com.minimes.inventory.domain.StockHistoryEntity;
import com.minimes.inventory.domain.StockReasonEnum;
import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.inventory.dto.response.StockHistoryResponse;
import com.minimes.inventory.dto.response.StockResponse;
import com.minimes.inventory.service.StockService;
import com.minimes.master.domain.ItemFixture;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** 재고 컨트롤러 단위 테스트, 응답 봉투와 오류 변환 */
@WebMvcTest(StockController.class)
class StockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StockService stockService;

    @Test
    void 현재고_목록을_봉투에_담아_내려준다() throws Exception {
        StockResponse view = resinView(10000L);
        given(stockService.getStocks()).willReturn(List.of(view));

        mockMvc.perform(get("/api/v1/stocks").header("X-Trace-Id", "trace-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "trace-1"))
                .andExpect(jsonPath("$.traceId").value("trace-1"))
                .andExpect(jsonPath("$.data.items[0].itemId").value(1))
                .andExpect(jsonPath("$.data.items[0].itemCode").value("RAW-RESIN"))
                .andExpect(jsonPath("$.data.items[0].type").value("RAW"))
                .andExpect(jsonPath("$.data.items[0].quantity").value(10000))
                .andExpect(jsonPath("$.data.items[0].safetyQuantity").value(3000))
                .andExpect(jsonPath("$.data.page.hasNext").value(false))
                .andExpect(jsonPath("$.error").doesNotExist());
    }

    @Test
    void 변동_내역의_시각은_Z로_끝나는_문자열이다() throws Exception {
        StockHistoryEntity history =
                StockHistoryEntity.create(1L, 500L, StockReasonEnum.RECEIPT, Instant.parse("2026-12-01T05:30:00Z"));
        given(stockService.getHistories(1L)).willReturn(List.of(StockHistoryResponse.from(history)));

        mockMvc.perform(get("/api/v1/stocks/1/histories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.data.items[0].delta").value(500))
                .andExpect(jsonPath("$.data.items[0].reason").value("RECEIPT"))
                .andExpect(jsonPath("$.data.items[0].lotNumber").doesNotExist())
                .andExpect(jsonPath("$.data.items[0].occurredAt").value("2026-12-01T05:30:00Z"));
    }

    @Test
    void 입고하면_201과_갱신된_재고를_내려준다() throws Exception {
        StockResponse view = resinView(10500L);
        given(stockService.receive(1L, new StockReceiptRequest(500L, null))).willReturn(view);

        mockMvc.perform(post("/api/v1/stocks/1/receipts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":500}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.quantity").value(10500));
    }

    @Test
    void 도메인_예외는_예외가_정한_상태와_코드로_내려준다() throws Exception {
        given(stockService.receive(1L, new StockReceiptRequest(0L, null)))
                .willThrow(new ClientErrorException(ClientErrorCode.INVALID_QUANTITY));
        given(stockService.getHistories(999L)).willThrow(new ClientErrorException(ClientErrorCode.ITEM_NOT_FOUND));

        mockMvc.perform(post("/api/v1/stocks/1/receipts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_QUANTITY"))
                .andExpect(jsonPath("$.data").doesNotExist());
        mockMvc.perform(get("/api/v1/stocks/999/histories"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));
    }

    @Test
    void 수량이_없거나_정수가_아니면_서비스를_부르지_않고_400을_내려준다() throws Exception {
        for (String body : List.of("{}", "{\"quantity\":1.5}", "{\"quantity\":\"abc\"}", "")) {
            mockMvc.perform(post("/api/v1/stocks/1/receipts")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
        }
        mockMvc.perform(get("/api/v1/stocks/abc/histories"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));

        verifyNoInteractions(stockService);
    }

    private StockResponse resinView(Long quantity) {
        return StockResponse.of(StockFixture.stock(1L, quantity), ItemFixture.resin());
    }
}
