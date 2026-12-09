package com.minimes.inventory.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 원료 LOT 배분 단위 테스트 */
class MaterialLotsTest {

    @Test
    void 앞에서부터_채우고_쓴_만큼만_남은_수량을_줄인다() {
        MaterialLotEntity first = materialLot(150L);
        MaterialLotEntity second = materialLot(500L);
        MaterialLotEntity third = materialLot(300L);

        List<MaterialUsage> usages = new MaterialLots(List.of(first, second, third)).allocate(200L);

        assertThat(usages).extracting(MaterialUsage::quantity).containsExactly(150L, 50L);
        assertThat(List.of(first, second, third))
                .extracting(MaterialLotEntity::getRemainingQuantity)
                .containsExactly(0L, 450L, 300L);
    }

    @Test
    void 남은_수량의_합이_모자라면_거부하고_아무것도_줄이지_않는다() {
        MaterialLotEntity first = materialLot(150L);
        MaterialLotEntity second = materialLot(40L);

        assertThatThrownBy(() -> new MaterialLots(List.of(first, second)).allocate(200L))
                .isInstanceOfSatisfying(ClientErrorException.class, e -> assertThat(e.getErrorCode())
                        .isEqualTo(ClientErrorCode.INSUFFICIENT_STOCK));
        assertThat(List.of(first, second))
                .extracting(MaterialLotEntity::getRemainingQuantity)
                .containsExactly(150L, 40L);
    }

    private MaterialLotEntity materialLot(Long quantity) {
        return MaterialLotEntity.create("RM-TEST", 1L, quantity, Instant.parse("2026-12-01T00:00:00Z"), null);
    }
}
