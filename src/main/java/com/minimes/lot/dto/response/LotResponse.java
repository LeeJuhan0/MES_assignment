package com.minimes.lot.dto.response;

import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotStatusEnum;
import com.minimes.master.domain.EquipmentEntity;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ProcessEntity;
import com.minimes.master.domain.Routing;
import java.time.Instant;
import java.util.Optional;

/** LOT 응답, 완료한 LOT 은 공정 이름이 완료 */
public record LotResponse(
        Long id,
        String lotNumber,
        String workOrderNumber,
        String itemName,
        String unit,
        Integer quantity,
        Long processId,
        String processCode,
        String processName,
        LotStatusEnum status,
        String equipmentName,
        Instant startedAt) {

    /** 공정 흐름에서 LOT 의 현재 공정과 설비를 찾아 품목과 함께 응답 생성 */
    public static LotResponse of(LotEntity lot, ItemEntity item, Routing routing) {
        Optional<ProcessEntity> process = Optional.ofNullable(routing.process(lot.getProcessId()));
        return new LotResponse(
                lot.getId(),
                lot.getLotNumber(),
                lot.getWorkOrderNumber(),
                item.getName(),
                item.getUnit(),
                lot.getQuantity(),
                lot.getProcessId(),
                process.map(ProcessEntity::getCode).orElse(null),
                process.map(ProcessEntity::getName).orElse("완료"),
                lot.getStatus(),
                Optional.ofNullable(routing.equipment(lot.getEquipmentId()))
                        .map(EquipmentEntity::getName)
                        .orElse(null),
                lot.getStartedAt());
    }
}
