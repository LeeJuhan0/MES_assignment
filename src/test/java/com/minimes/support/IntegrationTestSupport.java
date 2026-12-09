package com.minimes.support;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** 컨텍스트와 PostgreSQL 컨테이너를 공유하는 통합 테스트 기반 */
@SpringBootTest(properties = "mes.demo.enabled=true")
@AutoConfigureMockMvc
public abstract class IntegrationTestSupport {

    protected static final Long RESIN = 1L;
    protected static final Long TIO2 = 2L;
    protected static final Long PAINT_WHITE = 3L;

    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    static {
        POSTGRES.start();
    }

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    /** 테스트마다 변동 데이터를 지우고 시드 상태로 되돌림 */
    @BeforeEach
    void resetData() {
        jdbcTemplate.execute(
                "TRUNCATE stock_history, lot_inspection, lot_material_input, material_lot, lot_history, lot, work_order RESTART IDENTITY");
        jdbcTemplate.execute("ALTER SEQUENCE work_order_number_seq RESTART");
        jdbcTemplate.execute("ALTER SEQUENCE lot_number_seq RESTART");
        jdbcTemplate.execute("ALTER SEQUENCE material_lot_number_seq RESTART");
        jdbcTemplate.update("UPDATE stock SET quantity = 0");
    }

    /** DB 의 현재고 조회 */
    protected long quantityOf(Long itemId) {
        return jdbcTemplate.queryForObject("SELECT quantity FROM stock WHERE item_id = ?", Long.class, itemId);
    }

    /** DB 의 변동 이력 증감 합계 조회 */
    protected long historySumOf(Long itemId) {
        return jdbcTemplate.queryForObject(
                "SELECT COALESCE(SUM(delta), 0) FROM stock_history WHERE item_id = ?", Long.class, itemId);
    }

    /** DB 의 변동 이력 건수 조회 */
    protected long historyCountOf(Long itemId) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM stock_history WHERE item_id = ?", Long.class, itemId);
    }
}
