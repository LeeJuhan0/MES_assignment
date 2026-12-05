package com.minimes.demo.controller;

import com.minimes.demo.service.DemoService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 시연 데이터 초기화 API, 설정이 꺼져 있으면 등록하지 않음 */
@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(name = "mes.demo.enabled", havingValue = "true")
public class DemoController {

    private final DemoService demoService;

    /** 시연 데이터 초기화 */
    @PostMapping("/api/v1/demo/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        demoService.reset();
    }
}
