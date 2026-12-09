package com.minimes.inventory.domain;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import java.util.ArrayList;
import java.util.List;

/** 꺼낼 순서로 정렬한 원료 LOT 묶음 */
public record MaterialLots(List<MaterialLotEntity> ordered) {

    /** 앞에서부터 수량을 채울 때까지 차감하고 쓴 원료 LOT 과 수량 반환, 남은 수량의 합이 모자라면 아무것도 바꾸지 않고 거부 */
    public List<MaterialUsage> allocate(long quantity) {
        if (ordered.stream().mapToLong(MaterialLotEntity::getRemainingQuantity).sum() < quantity) {
            throw new ClientErrorException(ClientErrorCode.INSUFFICIENT_STOCK);
        }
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
