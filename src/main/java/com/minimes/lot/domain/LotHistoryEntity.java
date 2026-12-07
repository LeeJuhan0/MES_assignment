package com.minimes.lot.domain;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** LOT 이력 엔티티, 추가만 가능, LotEntity 의 전이 메서드만 만들고 LOT 과 함께 저장된다 */
@Entity
@Table(name = "lot_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LotHistoryEntity {

    private static final int MAX_WORKER_NAME_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lot_id", insertable = false, updatable = false)
    private Long lotId;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id", nullable = false, updatable = false)
    private LotEntity lot;

    @Column(nullable = false)
    private Long processId;

    @Column
    private Long equipmentId;

    @Column(nullable = false, length = 50)
    private String workerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LotActionEnum action;

    @Column
    private Integer goodQuantity;

    @Column
    private Integer defectQuantity;

    @Column(nullable = false)
    private Instant occurredAt;

    /** LOT 생성 이력 생성 */
    static LotHistoryEntity createCreated(LotEntity lot, String workerName, Instant occurredAt) {
        if (workerName.length() > MAX_WORKER_NAME_LENGTH) {
            throw new ClientErrorException(ClientErrorCode.VALIDATION_FAILED);
        }
        LotHistoryEntity history = new LotHistoryEntity();
        history.lot = lot;
        history.lotId = lot.getId();
        history.processId = lot.getProcessId();
        history.workerName = workerName;
        history.action = LotActionEnum.CREATE;
        history.occurredAt = occurredAt;
        return history;
    }

    /** 발행 취소 이력 생성 */
    static LotHistoryEntity createCancelled(LotEntity lot, String workerName, Instant occurredAt) {
        LotHistoryEntity history = createCreated(lot, workerName, occurredAt);
        history.action = LotActionEnum.CANCEL;
        return history;
    }

    /** 작업 시작 이력 생성 */
    static LotHistoryEntity createStarted(LotEntity lot, String workerName, Instant occurredAt) {
        LotHistoryEntity history = createCreated(lot, workerName, occurredAt);
        history.equipmentId = lot.getEquipmentId();
        history.action = LotActionEnum.START;
        return history;
    }

    /** 작업 완료 이력 생성, 전이하기 전의 LOT 으로 만든다 */
    static LotHistoryEntity createCompleted(
            LotEntity lot, String workerName, Integer goodQuantity, Integer defectQuantity, Instant occurredAt) {
        LotHistoryEntity history = createStarted(lot, workerName, occurredAt);
        history.action = LotActionEnum.COMPLETE;
        history.goodQuantity = goodQuantity;
        history.defectQuantity = defectQuantity;
        return history;
    }
}
