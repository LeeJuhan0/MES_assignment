package com.minimes.master.domain;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 완제품 하나의 배합, 소요 자재와 그 품목 */
public record Recipe(List<BomEntity> boms, Map<Long, ItemEntity> materials) {

    /** 소요 자재에 품목을 붙여 배합 생성 */
    public static Recipe of(List<BomEntity> boms, List<ItemEntity> items) {
        return new Recipe(boms, items.stream().collect(Collectors.toMap(ItemEntity::getId, Function.identity())));
    }

    /** 완제품 수량에 필요한 공정별 자재, 자재 식별자 오름차순 */
    public List<MaterialRequirement> requirements(long quantity) {
        return boms.stream()
                .sorted(Comparator.comparing(BomEntity::getMaterialItemId))
                .map(bom -> new MaterialRequirement(
                        bom.getProcessId(), materials.get(bom.getMaterialItemId()), bom.requiredFor(quantity)))
                .toList();
    }

    /** 한 공정에서 실제로 투입할 자재, 필요 수량이 0 인 것은 뺀다 */
    public List<MaterialRequirement> requirementsAt(Long processId, long quantity) {
        return requirements(quantity).stream()
                .filter(requirement -> requirement.processId().equals(processId))
                .filter(requirement -> requirement.required() > 0)
                .toList();
    }
}
