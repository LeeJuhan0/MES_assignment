package com.minimes.inventory.dto.response;

import com.minimes.inventory.domain.StockHistoryEntity;
import com.minimes.inventory.domain.StockReasonEnum;
import java.time.Instant;

/** 재고 변동 이력 응답 */
public record StockHistoryResponse(
        Long id, Long itemId, Long delta, StockReasonEnum reason, String lotNumber, Instant occurredAt) {

    /** 엔티티에서 응답 생성 */
    public static StockHistoryResponse from(StockHistoryEntity history) {
        return new StockHistoryResponse(
                history.getId(),
                history.getItemId(),
                history.getDelta(),
                history.getReason(),
                history.getLotNumber(),
                history.getOccurredAt());
    }
}
