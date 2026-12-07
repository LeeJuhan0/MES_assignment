package com.minimes.workorder.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.workorder.dto.request.WorkOrderCancelRequest;
import com.minimes.workorder.dto.request.WorkOrderCreateRequest;
import com.minimes.workorder.dto.response.WorkOrderResponse;
import com.minimes.workorder.service.WorkOrderIssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 작업지시 발행과 발행 취소 API */
@RestController
@RequiredArgsConstructor
public class WorkOrderIssueController {

    private final WorkOrderIssueService workOrderIssueService;

    /** 작업지시 발행 */
    @PostMapping("/api/v1/work-orders")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkOrderResponse> create(@Valid @RequestBody WorkOrderCreateRequest request) {
        return ApiResponse.of(workOrderIssueService.create(request));
    }

    /** 작업지시 발행 취소 */
    @PostMapping("/api/v1/work-orders/{workOrderId}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<WorkOrderResponse> cancel(
            @PathVariable Long workOrderId, @Valid @RequestBody WorkOrderCancelRequest request) {
        return ApiResponse.of(workOrderIssueService.cancel(workOrderId, request));
    }
}
