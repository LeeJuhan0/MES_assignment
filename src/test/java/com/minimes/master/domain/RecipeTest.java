package com.minimes.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/** 배합과 소요량 계산 단위 테스트 */
class RecipeTest {

    private final Recipe recipe = Recipe.of(
            List.of(
                    bom(ProcessFixture.WEIGHING, 2L, "0.250"),
                    bom(ProcessFixture.WEIGHING, 1L, "0.400"),
                    bom(ProcessFixture.TINTING, 2L, "0.010")),
            List.of(ItemFixture.resin(), ItemFixture.tio2()));

    @Test
    void 소요량은_단위당_수량에_수량을_곱하고_소수는_올린다() {
        assertThat(bom(ProcessFixture.WEIGHING, 1L, "0.400").requiredFor(500)).isEqualTo(200L);
        assertThat(bom(ProcessFixture.TINTING, 2L, "0.010").requiredFor(150)).isEqualTo(2L);
        assertThat(bom(ProcessFixture.TINTING, 2L, "0.010").requiredFor(100)).isEqualTo(1L);
    }

    @Test
    void 전체_소요_자재는_자재_식별자_순서로_내려준다() {
        assertThat(recipe.requirements(500))
                .extracting(requirement -> requirement.material().getId(), MaterialRequirement::required)
                .containsExactly(tuple(1L, 200L), tuple(2L, 125L), tuple(2L, 5L));
    }

    @Test
    void 공정의_소요_자재는_그_공정_것만_내려주고_수량이_0_이면_뺀다() {
        assertThat(recipe.requirementsAt(ProcessFixture.TINTING, 500))
                .extracting(MaterialRequirement::required)
                .containsExactly(5L);
        assertThat(recipe.requirementsAt(ProcessFixture.TINTING, 0)).isEmpty();
        assertThat(recipe.requirementsAt(ProcessFixture.FILLING, 500)).isEmpty();
    }

    private static BomEntity bom(Long processId, Long materialItemId, String quantityPerUnit) {
        BomEntity bom = new BomEntity();
        ReflectionTestUtils.setField(bom, "productItemId", 3L);
        ReflectionTestUtils.setField(bom, "processId", processId);
        ReflectionTestUtils.setField(bom, "materialItemId", materialItemId);
        ReflectionTestUtils.setField(bom, "quantityPerUnit", new BigDecimal(quantityPerUnit));
        return bom;
    }
}
