package com.minimes.workorder.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ListData;
import com.minimes.workorder.dto.response.MaterialCheckResponse;
import com.minimes.workorder.dto.response.WorkOrderResponse;
import com.minimes.workorder.service.WorkOrderQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 작업지시 조회 API */
@RestController
@RequiredArgsConstructor
public class WorkOrderQueryController {

    private final WorkOrderQueryService workOrderQueryService;

    /** 작업지시 목록과 진행률 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/work-orders")
    public ApiResponse<ListData<WorkOrderResponse>> getWorkOrders() {
        return ApiResponse.of(ListData.of(workOrderQueryService.getWorkOrders()));
    }

    /** 발행 전 자재 부족 확인 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/work-orders/material-check")
    public ApiResponse<ListData<MaterialCheckResponse>> checkMaterials(
            @RequestParam Long itemId, @RequestParam Integer quantity) {
        return ApiResponse.of(ListData.of(workOrderQueryService.checkMaterials(itemId, quantity)));
    }
}
