package com.minimes.inventory.domain;

import java.time.Instant;
import org.springframework.test.util.ReflectionTestUtils;

/** 테스트용 현재고 엔티티 생성 */
public final class StockFixture {

    private StockFixture() {}

    /** 품목의 현재고, 안전재고 3000 */
    public static StockEntity stock(Long itemId, Long quantity) {
        StockEntity stock = new StockEntity();
        ReflectionTestUtils.setField(stock, "id", itemId);
        ReflectionTestUtils.setField(stock, "itemId", itemId);
        ReflectionTestUtils.setField(stock, "quantity", quantity);
        ReflectionTestUtils.setField(stock, "safetyQuantity", 3000L);
        ReflectionTestUtils.setField(stock, "updatedAt", Instant.parse("2026-12-01T05:30:00Z"));
        return stock;
    }
}
