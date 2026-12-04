package com.minimes.inventory.policy;

import com.minimes.inventory.domain.MaterialLotModel;
import com.minimes.inventory.domain.MaterialLots;
import com.minimes.master.domain.ItemModel;
import java.util.List;
import lombok.RequiredArgsConstructor;

/** 등록된 정책 가운데 품목에 맞는 것을 골라 적용 */
@RequiredArgsConstructor
public class MaterialPickPolicies {

    private final List<MaterialPickPolicy> policies;

    /** 품목에 정해 둔 순서로 원료 LOT 정렬 */
    public MaterialLots arrange(ItemModel material, List<MaterialLotModel> materialLots) {
        return policies.stream()
                .filter(policy -> policy.supports(material.getPickPolicy()))
                .findFirst()
                .orElseThrow()
                .arrange(materialLots);
    }
}
