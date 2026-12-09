package com.minimes.master.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** 품질 기준 판정 단위 테스트 */
class QualitySpecEntityTest {

    @ParameterizedTest
    @CsvSource({
        "95.0, 1.00, true",
        "105.0, 0.00, true",
        "100.0, 0.40, true",
        "94.9, 0.40, false",
        "105.1, 0.40, false",
        "100.0, 1.01, false"
    })
    void 점도는_범위의_양_끝을_포함하고_색차는_상한을_포함해_판정한다(String viscosity, String colorDifference, boolean expected) {
        assertThat(QualitySpecFixture.paint().accepts(new BigDecimal(viscosity), new BigDecimal(colorDifference)))
                .isEqualTo(expected);
    }
}
