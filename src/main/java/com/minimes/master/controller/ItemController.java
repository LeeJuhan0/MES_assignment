package com.minimes.master.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ListData;
import com.minimes.master.dto.response.ItemResponse;
import com.minimes.master.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 품목 API */
@RestController
@RequiredArgsConstructor
public class ItemController {

    private final ItemService itemService;

    /** 품목 목록 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/items")
    public ApiResponse<ListData<ItemResponse>> getItems() {
        return ApiResponse.of(ListData.of(itemService.getItems()));
    }
}
