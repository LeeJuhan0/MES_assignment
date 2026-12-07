package com.minimes.master.domain;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import java.util.List;
import java.util.Optional;

/** 공정 흐름과 설비 묶음, 순서 오름차순의 공정 목록을 받는다 */
public record Routing(List<ProcessEntity> processes, List<EquipmentEntity> equipments) {

    /** 첫 공정 */
    public ProcessEntity first() {
        return processes.getFirst();
    }

    /** 식별자로 공정 찾기, 없으면 null */
    public ProcessEntity process(Long processId) {
        return processes.stream()
                .filter(process -> process.getId().equals(processId))
                .findFirst()
                .orElse(null);
    }

    /** 식별자로 설비 찾기, 없으면 null */
    public EquipmentEntity equipment(Long equipmentId) {
        return equipments.stream()
                .filter(equipment -> equipment.getId().equals(equipmentId))
                .findFirst()
                .orElse(null);
    }

    /** 다음 순서 공정, 마지막 공정이면 비어 있음 */
    public Optional<ProcessEntity> next(ProcessEntity process) {
        return processes.stream()
                .filter(next -> next.getSequence() == process.getSequence() + 1)
                .findFirst();
    }

    /** 검사 불합격 LOT 이 돌아갈 공정 */
    public ProcessEntity rework() {
        return processes.stream().filter(ProcessEntity::isRework).findFirst().orElseThrow();
    }

    /** 설비가 그 공정에 속하는지 확인 */
    public boolean hasEquipment(Long processId, Long equipmentId) {
        return equipments.stream()
                .anyMatch(equipment -> equipment.getId().equals(equipmentId)
                        && equipment.getProcessId().equals(processId));
    }

    /** 설비가 그 공정의 것이 아니면 거부 */
    public void verifyEquipment(Long processId, Long equipmentId) {
        if (!hasEquipment(processId, equipmentId)) {
            throw new ClientErrorException(ClientErrorCode.EQUIPMENT_MISMATCH);
        }
    }
}
