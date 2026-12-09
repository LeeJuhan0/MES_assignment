package com.minimes.lot.domain;

import com.minimes.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 제품 LOT 에 투입한 원료 LOT 기록 엔티티, 추가만 가능, 두 애그리거트를 잇는 독립 기록 */
@Entity
@AggregateRoot
@Table(name = "lot_material_input")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LotMaterialInputEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long lotId;

    @Column(nullable = false)
    private Long materialLotId;

    @Column(nullable = false)
    private Long processId;

    @Column(nullable = false)
    private Long quantity;

    @Column(nullable = false, length = 50)
    private String workerName;

    @Column(nullable = false)
    private Instant occurredAt;

    /** LOT 의 현재 공정에 투입한 기록 생성 */
    public static LotMaterialInputEntity create(
            LotEntity lot, Long materialLotId, long quantity, String workerName, Instant occurredAt) {
        LotMaterialInputEntity input = new LotMaterialInputEntity();
        input.lotId = lot.getId();
        input.materialLotId = materialLotId;
        input.processId = lot.getProcessId();
        input.quantity = quantity;
        input.workerName = workerName;
        input.occurredAt = occurredAt;
        return input;
    }
}
