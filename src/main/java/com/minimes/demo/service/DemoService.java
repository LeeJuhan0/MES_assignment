package com.minimes.demo.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 시연 데이터 초기화 유스케이스 */
@Service
@RequiredArgsConstructor
public class DemoService {

    private static final String INITIAL_RAW_STOCK =
            "(VALUES ('RAW-RESIN', 2000), ('RAW-TIO2', 1000), ('RAW-DISPERSANT', 100), ('RAW-CARBON', 50))"
                    + " AS v (code, quantity) JOIN item i ON i.code = v.code";

    private final JdbcTemplate jdbcTemplate;

    /** 작업지시, LOT, 이력, 재고 변동을 지우고 원료 재고를 초기 입고로 되돌림 */
    @Transactional
    public void reset() {
        jdbcTemplate.execute("TRUNCATE stock_history, lot_inspection, lot_material_input, material_lot,"
                + " lot_history, lot, work_order RESTART IDENTITY");
        jdbcTemplate.execute("ALTER SEQUENCE work_order_number_seq RESTART");
        jdbcTemplate.execute("ALTER SEQUENCE lot_number_seq RESTART");
        jdbcTemplate.execute("ALTER SEQUENCE material_lot_number_seq RESTART");
        jdbcTemplate.update("UPDATE stock SET quantity = 0, updated_at = now()");
        jdbcTemplate.update(
                "UPDATE stock s SET quantity = v.quantity FROM " + INITIAL_RAW_STOCK + " WHERE s.item_id = i.id");
        jdbcTemplate.update("INSERT INTO stock_history (item_id, delta, reason, occurred_at)"
                + " SELECT i.id, v.quantity, 'RECEIPT', now() FROM " + INITIAL_RAW_STOCK + " ORDER BY i.id");
        jdbcTemplate.update("INSERT INTO material_lot (lot_number, item_id, quantity, remaining_quantity, received_at)"
                + " SELECT 'RM-' || to_char(now() AT TIME ZONE 'Asia/Seoul', 'YYYYMMDD') || '-'"
                + " || lpad(nextval('material_lot_number_seq')::text, 3, '0'),"
                + " i.id, v.quantity, v.quantity, now() FROM " + INITIAL_RAW_STOCK + " ORDER BY i.id");
    }
}
