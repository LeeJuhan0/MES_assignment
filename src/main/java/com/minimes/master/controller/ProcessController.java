package com.minimes.master.controller;

import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ListData;
import com.minimes.master.dto.response.EquipmentResponse;
import com.minimes.master.dto.response.ProcessResponse;
import com.minimes.master.service.ProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 공정과 설비 조회 API */
@RestController
@RequiredArgsConstructor
public class ProcessController {

    private final ProcessService processService;

    /** 공정 목록 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/processes")
    public ApiResponse<ListData<ProcessResponse>> getProcesses() {
        return ApiResponse.of(ListData.of(processService.getProcesses()));
    }

    /** 설비 목록 조회 */
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/api/v1/equipments")
    public ApiResponse<ListData<EquipmentResponse>> getEquipments() {
        return ApiResponse.of(ListData.of(processService.getEquipments()));
    }
}
