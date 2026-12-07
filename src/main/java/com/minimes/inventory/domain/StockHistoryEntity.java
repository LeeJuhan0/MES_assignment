package com.minimes.inventory.domain;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 재고 변동 이력 엔티티, 추가만 가능 */
@Entity
@Table(name = "stock_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StockHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private Long delta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockReasonEnum reason;

    @Column
    private Long lotId;

    @Column(length = 30)
    private String lotNumber;

    @Column(nullable = false)
    private Instant occurredAt;

    /** LOT 과 무관한 변동 이력 생성 */
    public static StockHistoryEntity create(Long itemId, Long delta, StockReasonEnum reason, Instant occurredAt) {
        StockHistoryEntity history = new StockHistoryEntity();
        history.itemId = itemId;
        history.delta = delta;
        history.reason = reason;
        history.occurredAt = occurredAt;
        return history;
    }

    /** 입고 이력 생성, 수량은 1 이상 */
    public static StockHistoryEntity createReceipt(Long itemId, Long quantity, Instant occurredAt) {
        if (quantity < 1) {
            throw new ClientErrorException(ClientErrorCode.INVALID_QUANTITY);
        }
        return create(itemId, quantity, StockReasonEnum.RECEIPT, occurredAt);
    }

    /** LOT 에 따른 변동 이력 생성 */
    public static StockHistoryEntity createForLot(
            Long itemId, Long delta, StockReasonEnum reason, Long lotId, String lotNumber, Instant occurredAt) {
        StockHistoryEntity history = create(itemId, delta, reason, occurredAt);
        history.lotId = lotId;
        history.lotNumber = lotNumber;
        return history;
    }
}
