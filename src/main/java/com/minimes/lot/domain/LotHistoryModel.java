package com.minimes.lot.domain;

import com.minimes.core.exception.DomainException;
import com.minimes.core.exception.ErrorCode;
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

/** LOT 이력 엔티티, 추가만 가능 */
@Entity
@Table(name = "lot_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LotHistoryModel {

    private static final int MAX_WORKER_NAME_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long lotId;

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
    public static LotHistoryModel createCreated(LotModel lot, String workerName, Instant occurredAt) {
        if (workerName.length() > MAX_WORKER_NAME_LENGTH) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED);
        }
        LotHistoryModel history = new LotHistoryModel();
        history.lotId = lot.getId();
        history.processId = lot.getProcessId();
        history.workerName = workerName;
        history.action = LotActionEnum.CREATE;
        history.occurredAt = occurredAt;
        return history;
    }

    /** 발행 취소 이력 생성 */
    public static LotHistoryModel createCancelled(LotModel lot, String workerName, Instant occurredAt) {
        LotHistoryModel history = createCreated(lot, workerName, occurredAt);
        history.action = LotActionEnum.CANCEL;
        return history;
    }

    /** 작업 시작 이력 생성 */
    public static LotHistoryModel createStarted(LotModel lot, String workerName, Instant occurredAt) {
        LotHistoryModel history = createCreated(lot, workerName, occurredAt);
        history.equipmentId = lot.getEquipmentId();
        history.action = LotActionEnum.START;
        return history;
    }

    /** 작업 완료 이력 생성, 전이하기 전의 LOT 으로 만든다 */
    public static LotHistoryModel createCompleted(
            LotModel lot, String workerName, Integer goodQuantity, Integer defectQuantity, Instant occurredAt) {
        LotHistoryModel history = createStarted(lot, workerName, occurredAt);
        history.action = LotActionEnum.COMPLETE;
        history.goodQuantity = goodQuantity;
        history.defectQuantity = defectQuantity;
        return history;
    }
}
