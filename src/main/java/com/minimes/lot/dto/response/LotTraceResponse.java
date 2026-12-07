package com.minimes.lot.dto.response;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.lot.domain.InspectionResultEnum;
import com.minimes.lot.domain.LotActionEnum;
import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotHistoryEntity;
import com.minimes.lot.domain.LotInspectionEntity;
import com.minimes.lot.domain.LotMaterialInputEntity;
import com.minimes.master.domain.EquipmentEntity;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.Routing;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** LOT 추적 응답, 이력과 투입 원료와 검사 기록 */
public record LotTraceResponse(
        LotResponse lot,
        List<HistoryResponse> histories,
        List<MaterialInputResponse> materialInputs,
        List<InspectionResponse> inspections) {

    /** LOT 이력 한 건 */
    public record HistoryResponse(
            Long id,
            String lotNumber,
            String processName,
            String equipmentName,
            String workerName,
            LotActionEnum action,
            Integer goodQuantity,
            Integer defectQuantity,
            Instant occurredAt) {}

    /** 투입한 원료 LOT 한 건 */
    public record MaterialInputResponse(
            Long id,
            String materialLotNumber,
            String itemName,
            String unit,
            Long quantity,
            String processName,
            Instant occurredAt) {}

    /** 검사 기록 한 건 */
    public record InspectionResponse(
            Long id,
            BigDecimal viscosity,
            BigDecimal colorDifference,
            InspectionResultEnum result,
            String workerName,
            Instant inspectedAt) {}

    /** LOT 의 기록에 품목, 공정, 설비, 원료 LOT 을 찾아 붙여 응답 생성 */
    public static LotTraceResponse of(
            LotEntity lot,
            List<ItemEntity> items,
            Routing routing,
            List<LotHistoryEntity> histories,
            List<LotMaterialInputEntity> inputs,
            List<MaterialLotEntity> materialLots,
            List<LotInspectionEntity> inspections) {
        Map<Long, ItemEntity> itemById =
                items.stream().collect(Collectors.toMap(ItemEntity::getId, Function.identity()));
        Map<Long, MaterialLotEntity> materialLotById =
                materialLots.stream().collect(Collectors.toMap(MaterialLotEntity::getId, Function.identity()));
        return new LotTraceResponse(
                LotResponse.of(lot, itemById.get(lot.getItemId()), routing),
                histories.stream()
                        .map(history -> toHistory(history, lot.getLotNumber(), routing))
                        .toList(),
                inputs.stream()
                        .map(input -> toMaterialInput(
                                input, materialLotById.get(input.getMaterialLotId()), itemById, routing))
                        .toList(),
                inspections.stream().map(LotTraceResponse::toInspection).toList());
    }

    private static HistoryResponse toHistory(LotHistoryEntity history, String lotNumber, Routing routing) {
        return new HistoryResponse(
                history.getId(),
                lotNumber,
                routing.process(history.getProcessId()).getName(),
                Optional.ofNullable(routing.equipment(history.getEquipmentId()))
                        .map(EquipmentEntity::getName)
                        .orElse(null),
                history.getWorkerName(),
                history.getAction(),
                history.getGoodQuantity(),
                history.getDefectQuantity(),
                history.getOccurredAt());
    }

    private static MaterialInputResponse toMaterialInput(
            LotMaterialInputEntity input,
            MaterialLotEntity materialLot,
            Map<Long, ItemEntity> itemById,
            Routing routing) {
        ItemEntity material = itemById.get(materialLot.getItemId());
        return new MaterialInputResponse(
                input.getId(),
                materialLot.getLotNumber(),
                material.getName(),
                material.getUnit(),
                input.getQuantity(),
                routing.process(input.getProcessId()).getName(),
                input.getOccurredAt());
    }

    private static InspectionResponse toInspection(LotInspectionEntity inspection) {
        return new InspectionResponse(
                inspection.getId(),
                inspection.getViscosity(),
                inspection.getColorDifference(),
                inspection.getResult(),
                inspection.getWorkerName(),
                inspection.getInspectedAt());
    }
}
