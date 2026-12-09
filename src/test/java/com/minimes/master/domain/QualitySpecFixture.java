package com.minimes.master.domain;

import java.math.BigDecimal;
import org.springframework.test.util.ReflectionTestUtils;

/** 테스트용 품질 기준 엔티티 생성 */
public final class QualitySpecFixture {

    private QualitySpecFixture() {}

    /** 점도 95.0 이상 105.0 이하, 색차 1.00 이하 */
    public static QualitySpecEntity paint() {
        QualitySpecEntity spec = new QualitySpecEntity();
        ReflectionTestUtils.setField(spec, "viscosityMin", new BigDecimal("95.0"));
        ReflectionTestUtils.setField(spec, "viscosityMax", new BigDecimal("105.0"));
        ReflectionTestUtils.setField(spec, "colorDifferenceMax", new BigDecimal("1.00"));
        return spec;
    }
}
