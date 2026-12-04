package com.minimes.lot.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ListData;
import com.minimes.lot.dto.response.LotCountResponse;
import com.minimes.lot.dto.response.LotResponse;
import com.minimes.lot.dto.response.LotTraceResponse;
import com.minimes.lot.service.LotQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** LOT 조회와 추적 API */
@RestController
@RequiredArgsConstructor
public class LotQueryController {

    private final LotQueryService lotQueryService;

    /** 공정의 대기와 진행 중 LOT 목록 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/lots")
    public ApiResponse<ListData<LotResponse>> getLots(@RequestParam Long processId) {
        return ApiResponse.of(ListData.of(lotQueryService.getLots(processId)));
    }

    /** 공정별 LOT 수 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/lots/counts")
    public ApiResponse<ListData<LotCountResponse>> getCounts() {
        return ApiResponse.of(ListData.of(lotQueryService.getCounts()));
    }

    /** 최근 LOT 번호 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/lots/numbers")
    public ApiResponse<ListData<String>> getLotNumbers() {
        return ApiResponse.of(ListData.of(lotQueryService.getLotNumbers()));
    }

    /** LOT 번호로 이력 추적 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/lots/trace")
    public ApiResponse<LotTraceResponse> trace(@RequestParam String lotNumber) {
        return ApiResponse.of(lotQueryService.trace(lotNumber));
    }
}
