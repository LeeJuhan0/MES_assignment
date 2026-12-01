package com.minimes.core.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 현재 시각 공급용 Clock 빈 등록 */
@Configuration
public class ClockConfig {

    /** 한국 시간대 시스템 시계, 번호의 날짜 기준 */
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Seoul"));
    }
}
