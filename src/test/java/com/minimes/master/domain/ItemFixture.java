package com.minimes.master.domain;

import org.springframework.test.util.ReflectionTestUtils;

/** 테스트용 품목 엔티티 생성 */
public final class ItemFixture {

    private ItemFixture() {}

    /** 자재, 아크릴 수지 */
    public static ItemEntity resin() {
        return item(1L, "RAW-RESIN", "아크릴 수지", ItemTypeEnum.RAW, "kg", null);
    }

    /** 자재, 이산화티타늄 */
    public static ItemEntity tio2() {
        return item(2L, "RAW-TIO2", "이산화티타늄", ItemTypeEnum.RAW, "kg", null);
    }

    /** 완제품, 수성 페인트 백색 */
    public static ItemEntity paintWhite() {
        return item(3L, "FG-WP-WHITE", "수성 페인트 백색", ItemTypeEnum.PRODUCT, "L", 500);
    }

    private static ItemEntity item(Long id, String code, String name, ItemTypeEnum type, String unit, Integer lotSize) {
        ItemEntity item = new ItemEntity();
        ReflectionTestUtils.setField(item, "id", id);
        ReflectionTestUtils.setField(item, "code", code);
        ReflectionTestUtils.setField(item, "name", name);
        ReflectionTestUtils.setField(item, "type", type);
        ReflectionTestUtils.setField(item, "unit", unit);
        ReflectionTestUtils.setField(item, "lotSize", lotSize);
        return item;
    }
}
