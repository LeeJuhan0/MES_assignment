package com.minimes.inventory.dto.request;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.StockHistoryEntity;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

/** 자재 입고 요청, 사용 기한은 없어도 된다 */
public record StockReceiptRequest(@NotNull Long quantity, LocalDate expiresOn) {

    /** 입고 사유의 재고 변동 이력으로 변환 */
    public StockHistoryEntity toHistory(Long itemId, Instant receivedAt) {
        return StockHistoryEntity.createReceipt(itemId, quantity, receivedAt);
    }

    /** 입고 수량 전부가 남은 원료 LOT 으로 변환 */
    public MaterialLotEntity toMaterialLot(String lotNumber, Long itemId, Instant receivedAt) {
        return MaterialLotEntity.create(lotNumber, itemId, quantity, receivedAt, expiresOn);
    }
}
