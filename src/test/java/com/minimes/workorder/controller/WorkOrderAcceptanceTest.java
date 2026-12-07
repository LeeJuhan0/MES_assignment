package com.minimes.workorder.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimes.support.IntegrationTestSupport;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** 작업지시 인수 테스트, HTTP 요청부터 DB 까지 */
class WorkOrderAcceptanceTest extends IntegrationTestSupport {

    @Test
    void 품목_목록은_LOT_크기를_포함해_식별자_순서로_내려준다() throws Exception {
        mockMvc.perform(get("/api/v1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(6))
                .andExpect(jsonPath("$.data.items[0].code").value("RAW-RESIN"))
                .andExpect(jsonPath("$.data.items[0].lotSize").doesNotExist())
                .andExpect(jsonPath("$.data.items[2].type").value("PRODUCT"))
                .andExpect(jsonPath("$.data.items[2].lotSize").value(500));
    }

    @Test
    void 발행하면_LOT_크기로_나눈_첫_공정_대기_LOT_과_생성_이력이_생긴다() throws Exception {
        create("{\"itemId\":3,\"quantity\":1100,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.orderNumber", matchesPattern("WO-\\d{8}-001")))
                .andExpect(jsonPath("$.data.itemName").value("수성 페인트 백색"))
                .andExpect(jsonPath("$.data.quantity").value(1100))
                .andExpect(jsonPath("$.data.dueDate").value("2026-12-18"))
                .andExpect(jsonPath("$.data.lotCount").value(3))
                .andExpect(jsonPath("$.data.completedLotCount").value(0))
                .andExpect(jsonPath("$.data.progress").value(0));

        assertThat(jdbcTemplate.queryForList("SELECT quantity FROM lot ORDER BY id", Integer.class))
                .containsExactly(500, 500, 100);
        assertThat(jdbcTemplate.queryForList("SELECT lot_number FROM lot ORDER BY id", String.class))
                .allMatch(number -> number.matches("LOT-\\d{8}-00[123]"))
                .doesNotHaveDuplicates();
        assertThat(count("SELECT COUNT(*) FROM lot WHERE status = 'WAITING' AND process_id = 1 AND item_id = 3"))
                .isEqualTo(3);
        assertThat(count("SELECT COUNT(*) FROM lot_history WHERE action = 'CREATE' AND worker_name = '김생산'"))
                .isEqualTo(3);
    }

    @Test
    void 목록은_최근_발행_순이고_진행률은_LOT_의_공정_위치로_계산한다() throws Exception {
        create("{\"itemId\":3,\"quantity\":1000,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}");
        create("{\"itemId\":4,\"quantity\":400,\"dueDate\":\"2026-12-20\",\"workerName\":\"김생산\"}");
        jdbcTemplate.update("UPDATE lot SET status = 'COMPLETED', process_id = NULL, quantity = 480 WHERE id = 1");
        jdbcTemplate.update("UPDATE lot SET status = 'IN_PROGRESS', process_id = 2 WHERE id = 2");

        mockMvc.perform(get("/api/v1/work-orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(2))
                .andExpect(jsonPath("$.data.items[0].orderNumber", matchesPattern("WO-\\d{8}-002")))
                .andExpect(jsonPath("$.data.items[0].itemName").value("수성 페인트 회색"))
                .andExpect(jsonPath("$.data.items[0].progress").value(0))
                .andExpect(jsonPath("$.data.items[1].lotCount").value(2))
                .andExpect(jsonPath("$.data.items[1].completedLotCount").value(1))
                .andExpect(jsonPath("$.data.items[1].goodQuantity").value(480))
                .andExpect(jsonPath("$.data.items[1].progress").value(65));
    }

    @Test
    void 자재_확인은_필요_수량과_현재고와_부족_수량을_내려주고_재고를_바꾸지_않는다() throws Exception {
        jdbcTemplate.update("UPDATE stock SET quantity = 300 WHERE item_id = ?", RESIN);
        jdbcTemplate.update("UPDATE stock SET quantity = 2000 WHERE item_id = ?", TIO2);

        mockMvc.perform(get("/api/v1/work-orders/material-check?itemId=3&quantity=1000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(3))
                .andExpect(jsonPath("$.data.items[0].itemName").value("아크릴 수지"))
                .andExpect(jsonPath("$.data.items[0].unit").value("kg"))
                .andExpect(jsonPath("$.data.items[0].required").value(400))
                .andExpect(jsonPath("$.data.items[0].available").value(300))
                .andExpect(jsonPath("$.data.items[0].shortage").value(100))
                .andExpect(jsonPath("$.data.items[1].required").value(250))
                .andExpect(jsonPath("$.data.items[1].shortage").value(0))
                .andExpect(jsonPath("$.data.items[2].itemName").value("분산제"))
                .andExpect(jsonPath("$.data.items[2].required").value(20));

        assertThat(quantityOf(RESIN)).isEqualTo(300L);
    }

    @Test
    void 자재가_부족해도_발행은_된다() throws Exception {
        create("{\"itemId\":3,\"quantity\":500,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isCreated());

        assertThat(quantityOf(RESIN)).isZero();
    }

    @Test
    void 잘못된_요청은_거부하고_아무것도_만들지_않는다() throws Exception {
        create("{\"itemId\":3,\"quantity\":0,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_QUANTITY"));
        create("{\"itemId\":3,\"quantity\":100001,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_QUANTITY"));
        create("{\"itemId\":1,\"quantity\":100,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));
        create("{\"itemId\":999,\"quantity\":100,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));
        for (String body : List.of(
                "{\"itemId\":3,\"quantity\":100,\"workerName\":\"김생산\"}",
                "{\"itemId\":3,\"quantity\":100,\"dueDate\":\"12월 18일\",\"workerName\":\"김생산\"}",
                "{\"itemId\":3,\"quantity\":100,\"dueDate\":\"2026-12-18\",\"workerName\":\" \"}",
                "{\"itemId\":3,\"quantity\":1.5,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}")) {
            create(body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"));
        }
        mockMvc.perform(get("/api/v1/work-orders/material-check?itemId=3&quantity=0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("INVALID_QUANTITY"));
        mockMvc.perform(get("/api/v1/work-orders/material-check?itemId=1&quantity=10"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("ITEM_NOT_FOUND"));

        assertThat(count("SELECT COUNT(*) FROM work_order")).isZero();
        assertThat(count("SELECT COUNT(*) FROM lot")).isZero();
        assertThat(count("SELECT COUNT(*) FROM lot_history")).isZero();
    }

    @Test
    void 시작한_LOT_이_없으면_취소하고_LOT_은_취소_상태와_취소_이력을_갖는다() throws Exception {
        create("{\"itemId\":3,\"quantity\":1100,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}");

        cancel(1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cancelled").value(true))
                .andExpect(jsonPath("$.data.progress").value(0));

        assertThat(count("SELECT COUNT(*) FROM lot WHERE status = 'CANCELLED'")).isEqualTo(3);
        assertThat(count("SELECT COUNT(*) FROM lot_history WHERE action = 'CANCEL' AND worker_name = '박관리'"))
                .isEqualTo(3);
        mockMvc.perform(get("/api/v1/lots?processId=1"))
                .andExpect(jsonPath("$.data.items.length()").value(0));
        mockMvc.perform(get("/api/v1/work-orders"))
                .andExpect(jsonPath("$.data.items[0].cancelled").value(true));
    }

    @Test
    void 시작한_LOT_이_있거나_이미_취소했으면_409_이고_아무것도_바꾸지_않는다() throws Exception {
        create("{\"itemId\":3,\"quantity\":1100,\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}");
        jdbcTemplate.update("UPDATE lot SET status = 'IN_PROGRESS' WHERE id = 3");

        cancel(1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INVALID_LOT_TRANSITION"));
        assertThat(count("SELECT COUNT(*) FROM lot WHERE status = 'CANCELLED'")).isZero();
        assertThat(count("SELECT COUNT(*) FROM lot_history WHERE action = 'CANCEL'"))
                .isZero();

        jdbcTemplate.update("UPDATE lot SET status = 'WAITING' WHERE id = 3");
        cancel(1).andExpect(status().isOk());
        cancel(1).andExpect(status().isConflict());
        cancel(99)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("WORK_ORDER_NOT_FOUND"));
    }

    private ResultActions cancel(long workOrderId) throws Exception {
        return mockMvc.perform(post("/api/v1/work-orders/" + workOrderId + "/cancel")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"workerName\":\"박관리\"}"));
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/api/v1/work-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private long count(String sql) {
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
}
