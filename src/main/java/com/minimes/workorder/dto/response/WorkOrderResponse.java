package com.minimes.workorder.dto.response;

import com.minimes.lot.domain.LotSummary;
import com.minimes.master.domain.ItemEntity;
import com.minimes.workorder.domain.WorkOrderEntity;
import java.time.Instant;
import java.time.LocalDate;

/** 작업지시 응답, LOT 집계와 진행률 포함 */
public record WorkOrderResponse(
        Long id,
        String orderNumber,
        String itemName,
        Integer quantity,
        LocalDate dueDate,
        Instant createdAt,
        int lotCount,
        int completedLotCount,
        int goodQuantity,
        int progress,
        boolean cancelled) {

    /** 작업지시에 품목과 LOT 집계를 붙여 응답 생성 */
    public static WorkOrderResponse of(WorkOrderEntity workOrder, ItemEntity item, LotSummary summary) {
        return new WorkOrderResponse(
                workOrder.getId(),
                workOrder.getOrderNumber(),
                item.getName(),
                workOrder.getQuantity(),
                workOrder.getDueDate(),
                workOrder.getCreatedAt(),
                summary.lotCount(),
                summary.completedLotCount(),
                summary.goodQuantity(),
                summary.progress(),
                summary.cancelled());
    }
}
