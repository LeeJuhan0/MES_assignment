package com.minimes.lot.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.master.domain.ProcessFixture;
import com.minimes.master.domain.QualitySpecFixture;
import java.math.BigDecimal;
import java.time.Instant;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

/** LOT 상태 전이 단위 테스트, DB 없이 규칙만 */
class LotEntityTest {

    private static final Instant NOW = Instant.parse("2026-12-01T05:30:00Z");
    private static final Long FIRST = ProcessFixture.WEIGHING;
    private static final Long NEXT = ProcessFixture.DISPERSION;

    @Test
    void 만들면_첫_공정_대기_상태다() {
        LotEntity lot = lot();

        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.WAITING);
        assertThat(lot.getProcessId()).isEqualTo(FIRST);
        assertThat(lot.getQuantity()).isEqualTo(500);
    }

    @Test
    void 시작하면_설비를_잡고_진행_중이_되고_다시_시작할_수_없다() {
        LotEntity lot = lot();

        lot.start(1L, "이작업", NOW);

        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.IN_PROGRESS);
        assertThat(lot.getEquipmentId()).isEqualTo(1L);
        assertThat(lot.getStartedAt()).isEqualTo(NOW);
        assertRejected(() -> lot.start(1L, "이작업", NOW), ClientErrorCode.INVALID_LOT_TRANSITION);
    }

    @Test
    void 완료하면_양품_수로_줄어_다음_공정_대기가_되고_설비를_놓는다() {
        LotEntity lot = started();

        lot.complete(480, 20, NEXT, "이작업", NOW);

        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.WAITING);
        assertThat(lot.getProcessId()).isEqualTo(NEXT);
        assertThat(lot.getQuantity()).isEqualTo(480);
        assertThat(lot.getEquipmentId()).isNull();
        assertThat(lot.getStartedAt()).isNull();
    }

    @Test
    void 다음_공정이_없으면_완료가_된다() {
        LotEntity lot = started();

        lot.complete(500, 0, null, "이작업", NOW);

        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.COMPLETED);
        assertThat(lot.getProcessId()).isNull();
    }

    @Test
    void 양품이_없으면_다음_공정으로_가지_않고_그_공정에서_폐기된다() {
        LotEntity lot = started();

        lot.complete(0, 500, NEXT, "이작업", NOW);

        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.SCRAPPED);
        assertThat(lot.getProcessId()).isEqualTo(FIRST);
        assertThat(lot.getQuantity()).isZero();
    }

    @Test
    void 진행_중이_아니거나_수량이_맞지_않으면_완료를_거부하고_아무것도_바꾸지_않는다() {
        assertRejected(() -> lot().complete(500, 0, NEXT, "이작업", NOW), ClientErrorCode.INVALID_LOT_TRANSITION);

        LotEntity lot = started();
        assertRejected(() -> lot.complete(400, 50, NEXT, "이작업", NOW), ClientErrorCode.QUANTITY_MISMATCH);
        assertRejected(() -> lot.complete(501, -1, NEXT, "이작업", NOW), ClientErrorCode.INVALID_QUANTITY);
        assertThat(lot.getStatus()).isEqualTo(LotStatusEnum.IN_PROGRESS);
        assertThat(lot.getQuantity()).isEqualTo(500);
    }

    @Test
    void 첫_공정_대기일_때만_취소할_수_있다() {
        LotEntity waiting = lot();
        waiting.cancel(FIRST, "김생산", NOW);
        assertThat(waiting.getStatus()).isEqualTo(LotStatusEnum.CANCELLED);
        assertRejected(() -> waiting.cancel(FIRST, "김생산", NOW), ClientErrorCode.INVALID_LOT_TRANSITION);

        assertRejected(() -> started().cancel(FIRST, "김생산", NOW), ClientErrorCode.INVALID_LOT_TRANSITION);

        LotEntity moved = started();
        moved.complete(500, 0, NEXT, "이작업", NOW);
        assertRejected(() -> moved.cancel(FIRST, "김생산", NOW), ClientErrorCode.INVALID_LOT_TRANSITION);
    }

    @Test
    void 검사는_진행_중일_때만_하고_측정값을_기준으로_판정한다() {
        assertRejected(
                () -> lot().inspect(
                                QualitySpecFixture.paint(),
                                new BigDecimal("100.0"),
                                new BigDecimal("0.40"),
                                "박검사",
                                NOW),
                ClientErrorCode.INVALID_LOT_TRANSITION);

        LotEntity lot = started();
        assertThat(lot.inspect(QualitySpecFixture.paint(), new BigDecimal("100.0"), new BigDecimal("0.40"), "박검사", NOW))
                .isTrue();
        assertThat(lot.inspect(QualitySpecFixture.paint(), new BigDecimal("108.0"), new BigDecimal("0.40"), "박검사", NOW))
                .isFalse();
        assertRejected(
                () -> lot.inspect(
                        QualitySpecFixture.paint(), new BigDecimal("-1.0"), new BigDecimal("0.40"), "박검사", NOW),
                ClientErrorCode.VALIDATION_FAILED);
    }

    private static LotEntity lot() {
        return LotEntity.create("LOT-20261201-001", 1L, "WO-20261201-001", 3L, 500, FIRST, "김생산", NOW);
    }

    private static LotEntity started() {
        LotEntity lot = lot();
        lot.start(1L, "이작업", NOW);
        return lot;
    }

    private static void assertRejected(ThrowingCallable action, ClientErrorCode code) {
        assertThatThrownBy(action).isInstanceOfSatisfying(ClientErrorException.class, e -> assertThat(e.getErrorCode())
                .isEqualTo(code));
    }
}
