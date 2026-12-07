package com.minimes.workorder.dto.request;

import jakarta.validation.constraints.NotBlank;

/** 작업지시 발행 취소 요청 */
public record WorkOrderCancelRequest(@NotBlank String workerName) {}
