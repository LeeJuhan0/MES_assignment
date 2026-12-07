package com.minimes.lot.domain;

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
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** LOT 엔티티, 현재 공정과 상태 보유 */
@Entity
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

    /** 발행 날짜와 일련번호로 LOT 번호 생성 */
    public static String numberOf(LocalDate date, long sequence) {
        return "LOT-%s-%03d".formatted(date.format(DateTimeFormatter.BASIC_ISO_DATE), sequence);
    }

    /** 첫 공정 대기 상태 LOT 생성 */
    public static LotEntity create(
            String lotNumber, Long workOrderId, String workOrderNumber, Long itemId, Integer quantity, Long processId) {
        LotEntity lot = new LotEntity();
        lot.lotNumber = lotNumber;
        lot.workOrderId = workOrderId;
        lot.workOrderNumber = workOrderNumber;
        lot.itemId = itemId;
        lot.quantity = quantity;
        lot.processId = processId;
        lot.status = LotStatusEnum.WAITING;
        return lot;
    }

    /** 대기 상태일 때만 설비를 잡고 진행 중으로 전이 */
    public void start(Long equipmentId, Instant startedAt) {
        if (status != LotStatusEnum.WAITING) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        this.status = LotStatusEnum.IN_PROGRESS;
        this.equipmentId = equipmentId;
        this.startedAt = startedAt;
    }

    /** 첫 공정 대기 상태일 때만 취소, 원료를 쓴 LOT 은 되돌릴 수 없다 */
    public void cancel(Long firstProcessId) {
        if (status != LotStatusEnum.WAITING || !firstProcessId.equals(processId)) {
            throw new ClientErrorException(ClientErrorCode.INVALID_LOT_TRANSITION);
        }
        this.status = LotStatusEnum.CANCELLED;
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

    /** 양품 수로 줄이고 다음 공정 대기로, 다음 공정이 없으면 완료로 전이 */
    public void complete(Integer goodQuantity, Long nextProcessId) {
        this.quantity = goodQuantity;
        this.processId = nextProcessId;
        this.equipmentId = null;
        this.startedAt = null;
        this.status = nextProcessId == null ? LotStatusEnum.COMPLETED : LotStatusEnum.WAITING;
    }
}
