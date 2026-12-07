package com.minimes.lot.dto.request;

import com.minimes.lot.domain.InspectionResultEnum;
import com.minimes.lot.domain.LotInspectionEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

/** 작업 완료 요청, 점도와 색차는 검사 공정에서만 필수 */
public record LotCompleteRequest(
        @NotNull Integer goodQuantity,
        @NotNull Integer defectQuantity,
        @NotBlank String workerName,
        BigDecimal viscosity,
        BigDecimal colorDifference) {

    /** 검사 측정값이 모두 있는지 확인 */
    public boolean hasInspectionValues() {
        return viscosity != null && colorDifference != null;
    }

    /** 측정값과 판정을 검사 기록으로 변환 */
    public LotInspectionEntity toInspection(Long lotId, boolean passed, Instant inspectedAt) {
        InspectionResultEnum result = passed ? InspectionResultEnum.PASS : InspectionResultEnum.FAIL;
        return LotInspectionEntity.create(lotId, viscosity, colorDifference, result, workerName, inspectedAt);
    }
}
