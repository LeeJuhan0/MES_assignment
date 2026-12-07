package com.minimes.workorder.dto.response;

import com.minimes.master.domain.ItemEntity;

/** 자재 부족 확인 응답 */
public record MaterialCheckResponse(
        Long itemId, String itemName, String unit, long required, long available, long shortage) {

    /** 필요 수량과 현재고를 비교해 응답 생성, 부족 수량은 충분하면 0 */
    public static MaterialCheckResponse of(ItemEntity material, long required, long available) {
        return new MaterialCheckResponse(
                material.getId(),
                material.getName(),
                material.getUnit(),
                required,
                available,
                Math.max(0, required - available));
    }
}
