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
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** LOT 검사 기록 엔티티, 추가만 가능 */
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

    @Column(nullable = false)
    private Long lotId;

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

    /** 측정값과 판정으로 검사 기록 생성 */
    public static LotInspectionEntity create(
            Long lotId,
            BigDecimal viscosity,
            BigDecimal colorDifference,
            InspectionResultEnum result,
            String workerName,
            Instant inspectedAt) {
        verifyMeasurement(viscosity, MAX_VISCOSITY, 1);
        verifyMeasurement(colorDifference, MAX_COLOR_DIFFERENCE, 2);
        LotInspectionEntity inspection = new LotInspectionEntity();
        inspection.lotId = lotId;
        inspection.viscosity = viscosity;
        inspection.colorDifference = colorDifference;
        inspection.result = result;
        inspection.workerName = workerName;
        inspection.inspectedAt = inspectedAt;
        return inspection;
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
