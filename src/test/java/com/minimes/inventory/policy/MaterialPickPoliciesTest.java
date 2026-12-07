package com.minimes.inventory.policy;

import static org.assertj.core.api.Assertions.assertThat;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.MaterialUsage;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ItemFixture;
import com.minimes.master.domain.PickPolicyEnum;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** 원료 LOT 선택 정책 단위 테스트 */
class MaterialPickPoliciesTest {

    private final MaterialPickPolicies policies =
            new MaterialPickPolicies(List.of(new FifoPickPolicy(), new FefoPickPolicy()));

    @Test
    void 입고_순_품목은_먼저_입고한_원료_LOT_부터_쓰고_모자라면_다음_것으로_넘어간다() {
        List<MaterialLotEntity> materialLots = List.of(
                materialLot(2L, 500L, LocalDate.of(2027, 1, 31)), materialLot(1L, 150L, LocalDate.of(2027, 6, 30)));

        List<MaterialUsage> usages =
                policies.arrange(item(PickPolicyEnum.FIFO), materialLots).allocate(200L);

        assertThat(usages).extracting(usage -> usage.materialLot().getId()).containsExactly(1L, 2L);
        assertThat(usages).extracting(MaterialUsage::quantity).containsExactly(150L, 50L);
        assertThat(materialLots)
                .extracting(MaterialLotEntity::getRemainingQuantity)
                .containsExactly(450L, 0L);
    }

    @Test
    void 사용_기한_순_품목은_기한이_먼저_끝나는_원료_LOT_부터_쓰고_기한이_없는_것은_마지막이다() {
        List<MaterialLotEntity> materialLots = List.of(
                materialLot(1L, 150L, null),
                materialLot(2L, 150L, LocalDate.of(2027, 6, 30)),
                materialLot(3L, 150L, LocalDate.of(2027, 1, 31)));

        List<MaterialUsage> usages =
                policies.arrange(item(PickPolicyEnum.FEFO), materialLots).allocate(400L);

        assertThat(usages).extracting(usage -> usage.materialLot().getId()).containsExactly(3L, 2L, 1L);
        assertThat(usages).extracting(MaterialUsage::quantity).containsExactly(150L, 150L, 100L);
    }

    private ItemEntity item(PickPolicyEnum pickPolicy) {
        ItemEntity item = ItemFixture.resin();
        ReflectionTestUtils.setField(item, "pickPolicy", pickPolicy);
        return item;
    }

    private MaterialLotEntity materialLot(Long id, Long quantity, LocalDate expiresOn) {
        MaterialLotEntity materialLot =
                MaterialLotEntity.create("RM-" + id, 1L, quantity, Instant.parse("2026-12-01T00:00:00Z"), expiresOn);
        ReflectionTestUtils.setField(materialLot, "id", id);
        return materialLot;
    }
}
