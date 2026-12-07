package com.minimes.master.dto.response;

import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ItemTypeEnum;

/** 품목 응답 */
public record ItemResponse(Long id, String code, String name, ItemTypeEnum type, String unit, Integer lotSize) {

    /** 엔티티에서 응답 생성 */
    public static ItemResponse from(ItemEntity item) {
        return new ItemResponse(
                item.getId(), item.getCode(), item.getName(), item.getType(), item.getUnit(), item.getLotSize());
    }
}
