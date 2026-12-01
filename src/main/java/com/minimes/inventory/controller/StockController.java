package com.minimes.inventory.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ListData;
import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.inventory.dto.response.StockHistoryResponse;
import com.minimes.inventory.dto.response.StockResponse;
import com.minimes.inventory.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 재고 API */
@RestController
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    /** 현재고 목록 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/stocks")
    public ApiResponse<ListData<StockResponse>> getStocks() {
        return ApiResponse.of(ListData.of(stockService.getStocks()));
    }

    /** 품목의 재고 변동 내역 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/stocks/{itemId}/histories")
    public ApiResponse<ListData<StockHistoryResponse>> getHistories(@PathVariable Long itemId) {
        return ApiResponse.of(ListData.of(stockService.getHistories(itemId)));
    }

    /** 자재 입고 등록 */
    @PostMapping("/api/v1/stocks/{itemId}/receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockResponse> receive(
            @PathVariable Long itemId, @Valid @RequestBody StockReceiptRequest request) {
        return ApiResponse.of(stockService.receive(itemId, request));
    }
}
