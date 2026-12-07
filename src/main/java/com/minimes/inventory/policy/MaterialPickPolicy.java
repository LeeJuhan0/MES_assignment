package com.minimes.inventory.policy;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.MaterialLots;
import com.minimes.master.domain.PickPolicyEnum;
import java.util.List;

/** 원료 LOT 을 꺼내는 순서를 정하는 정책 */
public interface MaterialPickPolicy {

    /** 이 정책이 맡는 순서인지 확인 */
    boolean supports(PickPolicyEnum pickPolicy);

    /** 꺼낼 순서로 정렬 */
    MaterialLots arrange(List<MaterialLotEntity> materialLots);
}
