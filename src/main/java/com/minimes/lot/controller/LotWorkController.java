package com.minimes.lot.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.lot.dto.request.LotCompleteRequest;
import com.minimes.lot.dto.request.LotStartRequest;
import com.minimes.lot.dto.response.LotResponse;
import com.minimes.lot.service.LotWorkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 작업 시작과 완료 API */
@RestController
@RequiredArgsConstructor
public class LotWorkController {

    private final LotWorkService lotWorkService;

    /** 작업 시작 */
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/api/v1/lots/{id}/start")
    public ApiResponse<LotResponse> start(@PathVariable Long id, @Valid @RequestBody LotStartRequest request) {
        return ApiResponse.of(lotWorkService.start(id, request));
    }

    /** 작업 완료 */
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("/api/v1/lots/{id}/complete")
    public ApiResponse<LotResponse> complete(@PathVariable Long id, @Valid @RequestBody LotCompleteRequest request) {
        return ApiResponse.of(lotWorkService.complete(id, request));
    }
}
