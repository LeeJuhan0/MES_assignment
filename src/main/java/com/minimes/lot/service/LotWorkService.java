package com.minimes.lot.service;

import com.minimes.inventory.domain.StockHistoryModel;
import com.minimes.inventory.domain.StockReasonEnum;
import com.minimes.inventory.policy.MaterialPickPolicies;
import com.minimes.inventory.repository.MaterialLotRepository;
import com.minimes.inventory.repository.StockHistoryRepository;
import com.minimes.inventory.repository.StockRepository;
import com.minimes.lot.domain.LotHistoryModel;
import com.minimes.lot.domain.LotMaterialInputModel;
import com.minimes.lot.domain.LotModel;
import com.minimes.lot.dto.request.LotStartRequest;
import com.minimes.lot.dto.response.LotResponse;
import com.minimes.lot.repository.LotHistoryRepository;
import com.minimes.lot.repository.LotInspectionRepository;
import com.minimes.lot.repository.LotMaterialInputRepository;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemModel;
import com.minimes.master.domain.MaterialRequirement;
import com.minimes.master.domain.Recipe;
import com.minimes.master.domain.Routing;
import com.minimes.master.repository.BomRepository;
import com.minimes.master.repository.EquipmentRepository;
import com.minimes.master.repository.ItemRepository;
import com.minimes.master.repository.ProcessRepository;
import com.minimes.master.repository.QualitySpecRepository;
import java.time.Clock;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 작업 시작과 완료 유스케이스 */
@Service
@RequiredArgsConstructor
public class LotWorkService {

    private final LotRepository lotRepository;
    private final LotHistoryRepository lotHistoryRepository;
    private final LotMaterialInputRepository lotMaterialInputRepository;
    private final LotInspectionRepository lotInspectionRepository;
    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final MaterialLotRepository materialLotRepository;
    private final MaterialPickPolicies materialPickPolicies;
    private final ItemRepository itemRepository;
    private final ProcessRepository processRepository;
    private final EquipmentRepository equipmentRepository;
    private final BomRepository bomRepository;
    private final QualitySpecRepository qualitySpecRepository;
    private final Clock clock;

    /** LOT 전이, 공정 소요 자재 차감, 투입 기록을 한 트랜잭션으로 */
    @Transactional
    public LotResponse start(Long lotId, LotStartRequest request) {
        LotModel lot = lotRepository.get(lotId);
        Routing routing = routing();
        routing.verifyEquipment(lot.getProcessId(), request.equipmentId());

        Instant now = clock.instant();
        lot.start(request.equipmentId(), now);
        lotRepository.saveOrConflict(lot);
        lotHistoryRepository.save(LotHistoryModel.createStarted(lot, request.workerName(), now));
        Recipe.of(bomRepository.findAllByProductItemId(lot.getItemId()), itemRepository.findAll())
                .requirementsAt(lot.getProcessId(), lot.getQuantity())
                .forEach(requirement -> consume(lot, requirement, request.workerName(), now));
        return LotResponse.of(lot, itemRepository.get(lot.getItemId()), routing);
    }

    /** 자재 하나를 차감하고 품목의 선택 정책 순서로 원료 LOT 을 써서 투입 기록 추가 */
    private void consume(LotModel lot, MaterialRequirement requirement, String workerName, Instant now) {
        ItemModel material = requirement.material();
        stockRepository.decreaseOrThrow(material, requirement.required(), now);
        stockHistoryRepository.save(StockHistoryModel.createForLot(
                material.getId(),
                -requirement.required(),
                StockReasonEnum.CONSUME,
                lot.getId(),
                lot.getLotNumber(),
                now));
        // ponytail: 현재고 행 갱신이 같은 품목의 차감을 줄 세워서 원료 LOT 은 따로 잠그지 않음
        materialPickPolicies
                .arrange(
                        material,
                        materialLotRepository.findAllByItemIdAndRemainingQuantityGreaterThanOrderByIdAsc(
                                material.getId(), 0L))
                .allocate(requirement.required())
                .forEach(usage -> lotMaterialInputRepository.save(LotMaterialInputModel.create(
                        lot, usage.materialLot().getId(), usage.quantity(), workerName, now)));
    }

    private Routing routing() {
        return new Routing(processRepository.findAllByOrderBySequenceAsc(), equipmentRepository.findAll());
    }
}
