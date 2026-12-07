package com.minimes.lot.domain;

import com.minimes.master.domain.ProcessEntity;
import java.util.List;

/** 작업지시 하나의 LOT 집계, LOT 수와 완료 수와 양품 합계와 진행률과 취소 여부 */
public record LotSummary(int lotCount, int completedLotCount, int goodQuantity, int progress, boolean cancelled) {

    public static final LotSummary EMPTY = new LotSummary(0, 0, 0, 0, false);

    /** LOT 들이 끝낸 공정 수로 진행률 계산 */
    public static LotSummary of(List<LotEntity> lots, List<ProcessEntity> processes) {
        if (lots.isEmpty()) {
            return EMPTY;
        }
        List<LotEntity> completed = lots.stream()
                .filter(lot -> lot.getStatus() == LotStatusEnum.COMPLETED)
                .toList();
        int goodQuantity = completed.stream().mapToInt(LotEntity::getQuantity).sum();
        double steps =
                lots.stream().mapToDouble(lot -> finishedSteps(lot, processes)).sum();
        int progress = (int) Math.round(steps / (lots.size() * processes.size()) * 100);
        boolean cancelled = lots.stream().allMatch(lot -> lot.getStatus() == LotStatusEnum.CANCELLED);
        return new LotSummary(lots.size(), completed.size(), goodQuantity, progress, cancelled);
    }

    /** LOT 이 끝낸 공정 수, 진행 중인 공정은 0.5 */
    private static double finishedSteps(LotEntity lot, List<ProcessEntity> processes) {
        if (lot.getStatus() == LotStatusEnum.COMPLETED) {
            return processes.size();
        }
        int sequence = processes.stream()
                .filter(process -> process.getId().equals(lot.getProcessId()))
                .findFirst()
                .orElseThrow()
                .getSequence();
        if (lot.getStatus() == LotStatusEnum.IN_PROGRESS) {
            return sequence - 0.5;
        }
        return sequence - 1;
    }
}
