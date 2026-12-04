package com.minimes.lot.service;

import com.minimes.inventory.repository.MaterialLotRepository;
import com.minimes.lot.domain.LotMaterialInputModel;
import com.minimes.lot.domain.LotModel;
import com.minimes.lot.domain.LotStatusEnum;
import com.minimes.lot.dto.response.LotCountResponse;
import com.minimes.lot.dto.response.LotResponse;
import com.minimes.lot.dto.response.LotTraceResponse;
import com.minimes.lot.repository.LotHistoryRepository;
import com.minimes.lot.repository.LotInspectionRepository;
import com.minimes.lot.repository.LotMaterialInputRepository;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemModel;
import com.minimes.master.domain.Routing;
import com.minimes.master.repository.EquipmentRepository;
import com.minimes.master.repository.ItemRepository;
import com.minimes.master.repository.ProcessRepository;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** LOT 목록, 건수, 번호, 이력 추적 조회 유스케이스 */
@Service
@RequiredArgsConstructor
public class LotQueryService {

    private final LotRepository lotRepository;
    private final LotHistoryRepository lotHistoryRepository;
    private final LotMaterialInputRepository lotMaterialInputRepository;
    private final LotInspectionRepository lotInspectionRepository;
    private final MaterialLotRepository materialLotRepository;
    private final ItemRepository itemRepository;
    private final ProcessRepository processRepository;
    private final EquipmentRepository equipmentRepository;

    /** 공정의 대기와 진행 중 LOT 목록 조회 */
    @Transactional(readOnly = true)
    public List<LotResponse> getLots(Long processId) {
        Routing routing = routing();
        Map<Long, ItemModel> items =
                itemRepository.findAll().stream().collect(Collectors.toMap(ItemModel::getId, Function.identity()));
        return lotRepository.findAllByProcessIdAndStatusNotOrderByIdAsc(processId, LotStatusEnum.COMPLETED).stream()
                .map(lot -> LotResponse.of(lot, items.get(lot.getItemId()), routing))
                .toList();
    }

    /** 공정별 대기와 진행 중 LOT 수 조회 */
    @Transactional(readOnly = true)
    public List<LotCountResponse> getCounts() {
        return LotCountResponse.listOf(
                processRepository.findAllByOrderBySequenceAsc(),
                lotRepository.findAllByStatusNot(LotStatusEnum.COMPLETED));
    }

    /** 최근 LOT 번호 조회, 최신순 100건 */
    @Transactional(readOnly = true)
    public List<String> getLotNumbers() {
        return lotRepository.findTop100ByOrderByIdDesc().stream()
                .map(LotModel::getLotNumber)
                .toList();
    }

    /** LOT 번호로 이력, 투입 원료, 검사 기록 추적 */
    @Transactional(readOnly = true)
    public LotTraceResponse trace(String lotNumber) {
        LotModel lot = lotRepository.getByLotNumber(lotNumber.strip().toUpperCase());
        List<LotMaterialInputModel> inputs = lotMaterialInputRepository.findAllByLotIdOrderByIdAsc(lot.getId());
        List<Long> materialLotIds =
                inputs.stream().map(LotMaterialInputModel::getMaterialLotId).toList();
        return LotTraceResponse.of(
                lot,
                itemRepository.findAll(),
                routing(),
                lotHistoryRepository.findAllByLotIdOrderByIdAsc(lot.getId()),
                inputs,
                materialLotRepository.findAllById(materialLotIds),
                lotInspectionRepository.findAllByLotIdOrderByIdAsc(lot.getId()));
    }

    private Routing routing() {
        return new Routing(processRepository.findAllByOrderBySequenceAsc(), equipmentRepository.findAll());
    }
}
