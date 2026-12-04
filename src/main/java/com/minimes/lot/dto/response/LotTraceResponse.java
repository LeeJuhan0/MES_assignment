package com.minimes.lot.dto.response;

import com.minimes.inventory.domain.MaterialLotModel;
import com.minimes.lot.domain.InspectionResultEnum;
import com.minimes.lot.domain.LotActionEnum;
import com.minimes.lot.domain.LotHistoryModel;
import com.minimes.lot.domain.LotInspectionModel;
import com.minimes.lot.domain.LotMaterialInputModel;
import com.minimes.lot.domain.LotModel;
import com.minimes.master.domain.EquipmentModel;
import com.minimes.master.domain.ItemModel;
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
            LotModel lot,
            List<ItemModel> items,
            Routing routing,
            List<LotHistoryModel> histories,
            List<LotMaterialInputModel> inputs,
            List<MaterialLotModel> materialLots,
            List<LotInspectionModel> inspections) {
        Map<Long, ItemModel> itemById = items.stream().collect(Collectors.toMap(ItemModel::getId, Function.identity()));
        Map<Long, MaterialLotModel> materialLotById =
                materialLots.stream().collect(Collectors.toMap(MaterialLotModel::getId, Function.identity()));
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

    private static HistoryResponse toHistory(LotHistoryModel history, String lotNumber, Routing routing) {
        return new HistoryResponse(
                history.getId(),
                lotNumber,
                routing.process(history.getProcessId()).getName(),
                Optional.ofNullable(routing.equipment(history.getEquipmentId()))
                        .map(EquipmentModel::getName)
                        .orElse(null),
                history.getWorkerName(),
                history.getAction(),
                history.getGoodQuantity(),
                history.getDefectQuantity(),
                history.getOccurredAt());
    }

    private static MaterialInputResponse toMaterialInput(
            LotMaterialInputModel input, MaterialLotModel materialLot, Map<Long, ItemModel> itemById, Routing routing) {
        ItemModel material = itemById.get(materialLot.getItemId());
        return new MaterialInputResponse(
                input.getId(),
                materialLot.getLotNumber(),
                material.getName(),
                material.getUnit(),
                input.getQuantity(),
                routing.process(input.getProcessId()).getName(),
                input.getOccurredAt());
    }

    private static InspectionResponse toInspection(LotInspectionModel inspection) {
        return new InspectionResponse(
                inspection.getId(),
                inspection.getViscosity(),
                inspection.getColorDifference(),
                inspection.getResult(),
                inspection.getWorkerName(),
                inspection.getInspectedAt());
    }
}
