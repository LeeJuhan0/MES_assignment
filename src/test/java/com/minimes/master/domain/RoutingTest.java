package com.minimes.master.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import org.junit.jupiter.api.Test;

/** 공정 흐름 단위 테스트 */
class RoutingTest {

    private final Routing routing = ProcessFixture.routing();

    @Test
    void 다음_공정은_식별자가_아니라_순서로_찾는다() {
        ProcessEntity dispersion = routing.process(ProcessFixture.DISPERSION);

        assertThat(routing.first().getId()).isEqualTo(ProcessFixture.WEIGHING);
        assertThat(routing.next(dispersion)).map(ProcessEntity::getId).contains(ProcessFixture.TINTING);
    }

    @Test
    void 마지막_공정은_다음_공정이_없다() {
        assertThat(routing.next(routing.process(ProcessFixture.FILLING))).isEmpty();
    }

    @Test
    void 재작업_공정은_조색이다() {
        assertThat(routing.rework().getId()).isEqualTo(ProcessFixture.TINTING);
    }

    @Test
    void 다른_공정의_설비나_없는_설비는_거부한다() {
        routing.verifyEquipment(ProcessFixture.WEIGHING, 1L);

        assertThatThrownBy(() -> routing.verifyEquipment(ProcessFixture.WEIGHING, 2L))
                .isInstanceOfSatisfying(ClientErrorException.class, e -> assertThat(e.getErrorCode())
                        .isEqualTo(ClientErrorCode.EQUIPMENT_MISMATCH));
        assertThatThrownBy(() -> routing.verifyEquipment(ProcessFixture.WEIGHING, 99L))
                .isInstanceOf(ClientErrorException.class);
    }
}
