package com.minimes.inventory.domain;

import com.minimes.core.domain.AggregateRoot;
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

/** 재고 변동 이력 엔티티, 추가만 가능한 독립 장부, StockLedger 만 저장한다 */
@Entity
@AggregateRoot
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

    /** 입고 이력 생성, 수량은 1 이상 */
    public static StockHistoryEntity createReceipt(Long itemId, long quantity, Instant occurredAt) {
        return create(itemId, quantity, StockReasonEnum.RECEIPT, null, null, occurredAt);
    }

    /** 공정 투입 이력 생성, 수량만큼 줄어든 것으로 기록 */
    public static StockHistoryEntity createConsumed(
            Long itemId, long quantity, Long lotId, String lotNumber, Instant occurredAt) {
        StockHistoryEntity history = create(itemId, quantity, StockReasonEnum.CONSUME, lotId, lotNumber, occurredAt);
        history.delta = -quantity;
        return history;
    }

    /** 완제품 입고 이력 생성 */
    public static StockHistoryEntity createProduced(
            Long itemId, long quantity, Long lotId, String lotNumber, Instant occurredAt) {
        return create(itemId, quantity, StockReasonEnum.PRODUCE, lotId, lotNumber, occurredAt);
    }

    /** 수량이 1 이상일 때만 이력 생성, 부호는 사유에 따라 부르는 쪽이 정한다 */
    private static StockHistoryEntity create(
            Long itemId, long quantity, StockReasonEnum reason, Long lotId, String lotNumber, Instant occurredAt) {
        if (quantity < 1) {
            throw new ClientErrorException(ClientErrorCode.INVALID_QUANTITY);
        }
        StockHistoryEntity history = new StockHistoryEntity();
        history.itemId = itemId;
        history.delta = quantity;
        history.reason = reason;
        history.lotId = lotId;
        history.lotNumber = lotNumber;
        history.occurredAt = occurredAt;
        return history;
    }
}
