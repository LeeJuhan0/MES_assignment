package com.minimes.lot.domain;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.master.domain.QualitySpecEntity;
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
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** LOT 검사 기록 엔티티, 추가만 가능, LotEntity.inspect 만 만들고 LOT 과 함께 저장된다 */
@Entity
@Table(name = "lot_inspection")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LotInspectionEntity {

    private static final BigDecimal MAX_VISCOSITY = new BigDecimal("99999.9");
    private static final BigDecimal MAX_COLOR_DIFFERENCE = new BigDecimal("99.99");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "lot_id", insertable = false, updatable = false)
    private Long lotId;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lot_id", nullable = false, updatable = false)
    private LotEntity lot;

    @Column(nullable = false, precision = 6, scale = 1)
    private BigDecimal viscosity;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal colorDifference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InspectionResultEnum result;

    @Column(nullable = false, length = 50)
    private String workerName;

    @Column(nullable = false)
    private Instant inspectedAt;

    /** 측정값을 품질 기준으로 판정해 검사 기록 생성 */
    static LotInspectionEntity create(
            LotEntity lot,
            BigDecimal viscosity,
            BigDecimal colorDifference,
            QualitySpecEntity spec,
            String workerName,
            Instant inspectedAt) {
        verifyMeasurement(viscosity, MAX_VISCOSITY, 1);
        verifyMeasurement(colorDifference, MAX_COLOR_DIFFERENCE, 2);
        LotInspectionEntity inspection = new LotInspectionEntity();
        inspection.lot = lot;
        inspection.lotId = lot.getId();
        inspection.viscosity = viscosity;
        inspection.colorDifference = colorDifference;
        inspection.result =
                spec.accepts(viscosity, colorDifference) ? InspectionResultEnum.PASS : InspectionResultEnum.FAIL;
        inspection.workerName = workerName;
        inspection.inspectedAt = inspectedAt;
        return inspection;
    }

    /** 합격 판정인지 확인 */
    public boolean isPassed() {
        return result == InspectionResultEnum.PASS;
    }

    /** 측정값이 0 이상 상한 이하이고 소수 자릿수 안인지 확인 */
    private static void verifyMeasurement(BigDecimal value, BigDecimal max, int scale) {
        if (value.signum() < 0
                || value.compareTo(max) > 0
                || value.stripTrailingZeros().scale() > scale) {
            throw new ClientErrorException(ClientErrorCode.VALIDATION_FAILED);
        }
    }
}
