package com.minimes.inventory.dto.response;

import com.minimes.inventory.domain.StockEntity;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ItemTypeEnum;

/** 현재고 응답, 품목 정보 포함 */
public record StockResponse(
        Long itemId,
        String itemCode,
        String itemName,
        ItemTypeEnum type,
        String unit,
        Long quantity,
        Long safetyQuantity) {

    /** 현재고에 품목 정보를 붙여 응답 생성 */
    public static StockResponse of(StockEntity stock, ItemEntity item) {
        return new StockResponse(
                item.getId(),
                item.getCode(),
                item.getName(),
                item.getType(),
                item.getUnit(),
                stock.getQuantity(),
                stock.getSafetyQuantity());
    }
}
