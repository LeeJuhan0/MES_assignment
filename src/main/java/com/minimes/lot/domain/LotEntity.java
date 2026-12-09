package com.minimes.lot.domain;

import com.minimes.core.domain.AggregateRoot;
import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.master.domain.QualitySpecEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** LOT 엔티티, 현재 공정과 상태 보유, 이력과 검사 기록을 함께 저장하는 루트 */
@Entity
@AggregateRoot
@Table(name = "lot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String lotNumber;

    @Column(nullable = false)
    private Long workOrderId;

    @Column(nullable = false, length = 30)
    private String workOrderNumber;

    @Column(nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private Integer quantity;

    @Column
    private Long processId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LotStatusEnum status;

    @Column
    private Long equipmentId;

    @Column
    private Instant startedAt;

    @Version
    @Column(nullable = false)
    private Integer version;

    @Getter(AccessLevel.NONE)
    @OneToMany(
            mappedBy = "lot",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private final List<LotHistoryEntity> histories = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @OneToMany(
            mappedBy = "lot",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private final List<LotInspectionEntity> inspections = new ArrayList<>();

    /** 발행 날짜와 일련번호로 LOT 번호 생성 */
    public static String numberOf(LocalDate date, long sequence) {
        return "LOT-%s-%03d".formatted(date.format(DateTimeFormatter.BASIC_ISO_DATE), sequence);
    }

    /** 첫 공정 대기 상태 LOT 과 생성 이력 생성 */
    public static LotEntity create(
            String lotNumber,
            Long workOrderId,
            String workOrderNumber,
            Long itemId,
            Integer quantity,
            Long processId,
            String workerName,
            Instant createdAt) {
        LotEntity lot = new LotEntity();
        lot.lotNumber = lotNumber;
        lot.workOrderId = workOrderId;
        lot.workOrderNumber = workOrderNumber;
        lot.itemId = itemId;
        lot.quantity = quantity;
        lot.processId = processId;
        lot.status = LotStatusEnum.WAITING;
        lot.histories.add(LotHistoryEntity.createCreated(lot, workerName, createdAt));
        return lot;
    }

    /** 대기 상태일 때만 설비를 잡고 진행 중으로 전이, 시작 이력 추가 */
    public void start(Long equipmentId, String workerName, Instant startedAt) {
        if (status != LotStatusEnum.WAITING) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        this.status = LotStatusEnum.IN_PROGRESS;
        this.equipmentId = equipmentId;
        this.startedAt = startedAt;
        histories.add(LotHistoryEntity.createStarted(this, workerName, startedAt));
    }

    /** 첫 공정 대기 상태일 때만 취소, 원료를 쓴 LOT 은 되돌릴 수 없다, 취소 이력 추가 */
    public void cancel(Long firstProcessId, String workerName, Instant occurredAt) {
        if (status != LotStatusEnum.WAITING || !firstProcessId.equals(processId)) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        this.status = LotStatusEnum.CANCELLED;
        histories.add(LotHistoryEntity.createCancelled(this, workerName, occurredAt));
    }

    /** 진행 중이고 양품과 불량이 음수가 아니며 합이 수량과 같은지 확인 */
    public void verifyCompletable(int goodQuantity, int defectQuantity) {
        if (status != LotStatusEnum.IN_PROGRESS) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        if (goodQuantity < 0 || defectQuantity < 0) {
            throw new ClientErrorException(ClientErrorCode.INVALID_QUANTITY);
        }
        if (goodQuantity + defectQuantity != quantity) {
            throw new ClientErrorException(ClientErrorCode.QUANTITY_MISMATCH);
        }
    }

    /** 진행 중인 LOT 의 측정값을 품질 기준으로 판정해 검사 기록 추가, 합격 여부 반환 */
    public boolean inspect(
            QualitySpecEntity spec,
            BigDecimal viscosity,
            BigDecimal colorDifference,
            String workerName,
            Instant inspectedAt) {
        if (status != LotStatusEnum.IN_PROGRESS) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        LotInspectionEntity inspection =
                LotInspectionEntity.create(this, viscosity, colorDifference, spec, workerName, inspectedAt);
        inspections.add(inspection);
        return inspection.isPassed();
    }

    /** 수량을 확인하고 양품 수로 줄여 다음 공정 대기로, 다음 공정이 없으면 완료로, 양품이 없으면 그 공정에서 폐기로 전이, 완료 이력 추가 */
    public void complete(
            int goodQuantity, int defectQuantity, Long nextProcessId, String workerName, Instant occurredAt) {
        verifyCompletable(goodQuantity, defectQuantity);
        histories.add(LotHistoryEntity.createCompleted(this, workerName, goodQuantity, defectQuantity, occurredAt));
        this.quantity = goodQuantity;
        this.equipmentId = null;
        this.startedAt = null;
        if (goodQuantity == 0) {
            this.status = LotStatusEnum.SCRAPPED;
            return;
        }
        this.processId = nextProcessId;
        this.status = nextProcessId == null ? LotStatusEnum.COMPLETED : LotStatusEnum.WAITING;
    }
}
