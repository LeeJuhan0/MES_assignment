package com.minimes.lot.dto.response;

import com.minimes.lot.domain.LotModel;
import com.minimes.lot.domain.LotStatusEnum;
import com.minimes.master.domain.EquipmentModel;
import com.minimes.master.domain.ItemModel;
import com.minimes.master.domain.ProcessModel;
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
    public static LotResponse of(LotModel lot, ItemModel item, Routing routing) {
        Optional<ProcessModel> process = Optional.ofNullable(routing.process(lot.getProcessId()));
        return new LotResponse(
                lot.getId(),
                lot.getLotNumber(),
                lot.getWorkOrderNumber(),
                item.getName(),
                item.getUnit(),
                lot.getQuantity(),
                lot.getProcessId(),
                process.map(ProcessModel::getCode).orElse(null),
                process.map(ProcessModel::getName).orElse("완료"),
                lot.getStatus(),
                Optional.ofNullable(routing.equipment(lot.getEquipmentId()))
                        .map(EquipmentModel::getName)
                        .orElse(null),
                lot.getStartedAt());
    }
}
