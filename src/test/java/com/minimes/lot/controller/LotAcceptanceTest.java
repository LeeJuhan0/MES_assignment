package com.minimes.lot.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.minimes.support.IntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** LOT 인수 테스트, 작업 시작과 완료와 추적 */
class LotAcceptanceTest extends IntegrationTestSupport {

    private static final Long PAINT_GRAY = 4L;
    private static final Long DISPERSANT = 5L;
    private static final Long CARBON = 6L;

    @Test
    void 공정과_설비를_순서대로_내려준다() throws Exception {
        mockMvc.perform(get("/api/v1/processes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(5))
                .andExpect(jsonPath("$.data.items[0].code").value("WEIGHING"))
                .andExpect(jsonPath("$.data.items[2].name").value("조색"))
                .andExpect(jsonPath("$.data.items[4].code").value("FILLING"));
        mockMvc.perform(get("/api/v1/equipments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items.length()").value(6))
                .andExpect(jsonPath("$.data.items[0].name").value("계량대 1호"))
                .andExpect(jsonPath("$.data.items[0].processId").value(1));
    }

    @Test
    void 시작하면_원료를_먼저_입고한_LOT_부터_차감하고_투입_기록을_남긴다() throws Exception {
        receive(RESIN, 150);
        receive(RESIN, 500);
        receive(TIO2, 500);
        receive(DISPERSANT, 50);
        issue(PAINT_WHITE, 500);

        start(1, 1)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.data.equipmentName").value("계량대 1호"))
                .andExpect(jsonPath("$.data.processCode").value("WEIGHING"));

        assertThat(quantityOf(RESIN)).isEqualTo(450L);
        assertThat(quantityOf(TIO2)).isEqualTo(375L);
        assertThat(quantityOf(DISPERSANT)).isEqualTo(40L);
        assertThat(jdbcTemplate.queryForList(
                        "SELECT remaining_quantity FROM material_lot WHERE item_id = 1 ORDER BY id", Long.class))
                .containsExactly(0L, 450L);
        mockMvc.perform(get("/api/v1/lots/trace?lotNumber= lot-" + today() + "-001 "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.histories.length()").value(2))
                .andExpect(jsonPath("$.data.histories[1].action").value("START"))
                .andExpect(jsonPath("$.data.histories[1].equipmentName").value("계량대 1호"))
                .andExpect(jsonPath("$.data.materialInputs.length()").value(4))
                .andExpect(jsonPath("$.data.materialInputs[0].itemName").value("아크릴 수지"))
                .andExpect(jsonPath("$.data.materialInputs[0].quantity").value(150))
                .andExpect(jsonPath("$.data.materialInputs[1].quantity").value(50));
        mockMvc.perform(get("/api/v1/stocks/1/histories"))
                .andExpect(jsonPath("$.data.items[0].reason").value("CONSUME"))
                .andExpect(jsonPath("$.data.items[0].delta").value(-200))
                .andExpect(jsonPath("$.data.items[0].lotNumber").value("LOT-" + today() + "-001"));
    }

    @Test
    void 사용_기한_순_품목은_나중에_입고했어도_기한이_먼저_끝나는_원료_LOT_부터_쓴다() throws Exception {
        receive(RESIN, 150, "2027-06-30");
        receive(RESIN, 500, "2027-01-31");
        receive(TIO2, 500);
        receive(DISPERSANT, 50);
        issue(PAINT_WHITE, 500);

        start(1, 1).andExpect(status().isOk());

        assertThat(jdbcTemplate.queryForList(
                        "SELECT remaining_quantity FROM material_lot WHERE item_id = 1 ORDER BY id", Long.class))
                .containsExactly(150L, 300L);
    }

    @Test
    void 자재가_부족하면_거부하고_아무것도_바꾸지_않는다() throws Exception {
        receive(RESIN, 500);
        receive(TIO2, 100);
        receive(DISPERSANT, 50);
        issue(PAINT_WHITE, 500);

        start(1, 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error.code").value("INSUFFICIENT_STOCK"))
                .andExpect(jsonPath("$.error.details[0].itemName").value("이산화티타늄"))
                .andExpect(jsonPath("$.error.details[0].required").value(125))
                .andExpect(jsonPath("$.error.details[0].available").value(100));

        assertThat(quantityOf(RESIN)).isEqualTo(500L);
        assertThat(statusOf(1)).isEqualTo("WAITING");
        assertThat(count("lot_material_input")).isZero();
        assertThat(count("lot_history")).isEqualTo(1L);
    }

    private void receiveAll() throws Exception {
        receive(RESIN, 1000);
        receive(TIO2, 1000);
        receive(DISPERSANT, 100);
        receive(CARBON, 50);
    }

    private void receive(Long itemId, int quantity) throws Exception {
        mockMvc.perform(post("/api/v1/stocks/" + itemId + "/receipts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":" + quantity + "}"))
                .andExpect(status().isCreated());
    }

    private void receive(Long itemId, int quantity, String expiresOn) throws Exception {
        mockMvc.perform(post("/api/v1/stocks/" + itemId + "/receipts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":" + quantity + ",\"expiresOn\":\"" + expiresOn + "\"}"))
                .andExpect(status().isCreated());
    }

    private ResultActions issue(Long itemId, int quantity) throws Exception {
        return mockMvc.perform(post("/api/v1/work-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itemId\":" + itemId + ",\"quantity\":" + quantity
                        + ",\"dueDate\":\"2026-12-18\",\"workerName\":\"김생산\"}"));
    }

    private ResultActions start(int lotId, int equipmentId) throws Exception {
        return mockMvc.perform(post("/api/v1/lots/" + lotId + "/start")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"equipmentId\":" + equipmentId + ",\"workerName\":\"이작업\"}"));
    }

    private ResultActions complete(int lotId, int good, int defect) throws Exception {
        return mockMvc.perform(post("/api/v1/lots/" + lotId + "/complete")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"goodQuantity\":" + good + ",\"defectQuantity\":" + defect + ",\"workerName\":\"이작업\"}"));
    }

    private void startAndComplete(int lotId, int equipmentId, int good, int defect) throws Exception {
        start(lotId, equipmentId).andExpect(status().isOk());
        complete(lotId, good, defect).andExpect(status().isOk());
    }

    private String statusOf(int lotId) {
        return jdbcTemplate.queryForObject("SELECT status FROM lot WHERE id = ?", String.class, lotId);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("SELECT count(*) FROM " + table, Long.class);
    }

    private String today() {
        return java.time.LocalDate.now(java.time.ZoneId.of("Asia/Seoul"))
                .format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE);
    }
}
