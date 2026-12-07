package com.minimes.inventory.policy;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.MaterialLots;
import com.minimes.master.domain.PickPolicyEnum;
import java.util.Comparator;
import java.util.List;

/** 먼저 입고한 원료 LOT 부터 꺼내는 정책 */
public class FifoPickPolicy implements MaterialPickPolicy {

    @Override
    public boolean supports(PickPolicyEnum pickPolicy) {
        return pickPolicy == PickPolicyEnum.FIFO;
    }

    @Override
    public MaterialLots arrange(List<MaterialLotEntity> materialLots) {
        return new MaterialLots(materialLots.stream()
                .sorted(Comparator.comparing(MaterialLotEntity::getId))
                .toList());
    }
}
