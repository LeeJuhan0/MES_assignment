package com.minimes.lot.domain;

import java.util.List;

/** LOT 상태, 대기와 진행 중과 완료와 취소 */
public enum LotStatusEnum {
    WAITING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /** 작업 화면에 보이는 상태, 대기와 진행 중 */
    public static List<LotStatusEnum> open() {
        return List.of(WAITING, IN_PROGRESS);
    }
}
