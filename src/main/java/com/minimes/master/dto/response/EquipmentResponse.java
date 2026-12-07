package com.minimes.master.dto.response;

import com.minimes.master.domain.EquipmentEntity;

/** 설비 응답 */
public record EquipmentResponse(Long id, String name, Long processId) {

    /** 엔티티에서 응답 생성 */
    public static EquipmentResponse from(EquipmentEntity equipment) {
        return new EquipmentResponse(equipment.getId(), equipment.getName(), equipment.getProcessId());
    }
}
