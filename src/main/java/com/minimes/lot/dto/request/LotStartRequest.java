package com.minimes.lot.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 작업 시작 요청 */
public record LotStartRequest(@NotNull Long equipmentId, @NotBlank String workerName) {}
