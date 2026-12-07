package com.minimes.inventory.domain;

import java.util.ArrayList;
import java.util.List;

/** 꺼낼 순서로 정렬한 원료 LOT 묶음 */
public record MaterialLots(List<MaterialLotEntity> ordered) {

    /** 앞에서부터 수량을 채울 때까지 차감하고 쓴 원료 LOT 과 수량 반환 */
    public List<MaterialUsage> allocate(long quantity) {
        List<MaterialUsage> usages = new ArrayList<>();
        long rest = quantity;
        for (MaterialLotEntity materialLot : ordered) {
            if (rest == 0) {
                break;
            }
            long used = Math.min(rest, materialLot.getRemainingQuantity());
            materialLot.consume(used);
            usages.add(new MaterialUsage(materialLot, used));
            rest -= used;
        }
        return usages;
    }
}
