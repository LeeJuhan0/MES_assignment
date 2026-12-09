package com.minimes.inventory.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/** 자재 입고 요청, 사용 기한은 없어도 된다 */
public record StockReceiptRequest(@NotNull Long quantity, LocalDate expiresOn) {}
