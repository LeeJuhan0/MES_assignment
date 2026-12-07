package com.minimes.lot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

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
}
