package com.minimes.workorder.dto.request;

import com.minimes.workorder.domain.WorkOrderEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;

/** 작업지시 발행 요청 */
public record WorkOrderCreateRequest(
        @NotNull Long itemId, @NotNull Integer quantity, @NotNull LocalDate dueDate, @NotBlank String workerName) {

    /** 번호와 발행 시각을 붙여 작업지시로 변환 */
    public WorkOrderEntity toWorkOrder(String orderNumber, Instant createdAt) {
        return WorkOrderEntity.create(orderNumber, itemId, quantity, dueDate, createdAt);
    }
}
