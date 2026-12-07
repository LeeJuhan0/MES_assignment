package com.minimes.inventory.policy;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.MaterialLots;
import com.minimes.master.domain.PickPolicyEnum;
import java.util.Comparator;
import java.util.List;

/** 사용 기한이 먼저 끝나는 원료 LOT 부터 꺼내는 정책, 기한이 없으면 뒤로 보내고 같으면 입고 순 */
public class FefoPickPolicy implements MaterialPickPolicy {

    @Override
    public boolean supports(PickPolicyEnum pickPolicy) {
        return pickPolicy == PickPolicyEnum.FEFO;
    }

    @Override
    public MaterialLots arrange(List<MaterialLotEntity> materialLots) {
        return new MaterialLots(materialLots.stream()
                .sorted(Comparator.comparing(
                                MaterialLotEntity::getExpiresOn, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(MaterialLotEntity::getId))
                .toList());
    }
}
