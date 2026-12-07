package com.minimes.lot.service;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.inventory.domain.StockHistoryEntity;
import com.minimes.inventory.domain.StockReasonEnum;
import com.minimes.inventory.policy.MaterialPickPolicies;
import com.minimes.inventory.repository.MaterialLotRepository;
import com.minimes.inventory.repository.StockHistoryRepository;
import com.minimes.inventory.repository.StockRepository;
import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotHistoryEntity;
import com.minimes.lot.domain.LotMaterialInputEntity;
import com.minimes.lot.dto.request.LotCompleteRequest;
import com.minimes.lot.dto.request.LotStartRequest;
import com.minimes.lot.dto.response.LotResponse;
import com.minimes.lot.repository.LotHistoryRepository;
import com.minimes.lot.repository.LotInspectionRepository;
import com.minimes.lot.repository.LotMaterialInputRepository;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.MaterialRequirement;
import com.minimes.master.domain.ProcessEntity;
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
        LotEntity lot = lotRepository.get(lotId);
        Routing routing = routing();
        routing.verifyEquipment(lot.getProcessId(), request.equipmentId());

        Instant now = clock.instant();
        lot.start(request.equipmentId(), now);
        lotRepository.saveOrConflict(lot);
        lotHistoryRepository.save(LotHistoryEntity.createStarted(lot, request.workerName(), now));
        Recipe.of(bomRepository.findAllByProductItemId(lot.getItemId()), itemRepository.findAll())
                .requirementsAt(lot.getProcessId(), lot.getQuantity())
                .forEach(requirement -> consume(lot, requirement, request.workerName(), now));
        return LotResponse.of(lot, itemRepository.get(lot.getItemId()), routing);
    }

    /** 검사 공정은 판정 기록, 불합격이면 재작업 공정으로, 마지막 공정이면 완제품 입고 */
    @Transactional
    public LotResponse complete(Long lotId, LotCompleteRequest request) {
        LotEntity lot = lotRepository.get(lotId);
        lot.verifyCompletable(request.goodQuantity(), request.defectQuantity());

        Routing routing = routing();
        ProcessEntity current = routing.process(lot.getProcessId());
        Instant now = clock.instant();
        lotHistoryRepository.save(LotHistoryEntity.createCompleted(
                lot, request.workerName(), request.goodQuantity(), request.defectQuantity(), now));
        Long nextProcessId = inspect(lot, current, request, now)
                ? routing.next(current).map(ProcessEntity::getId).orElse(null)
                : routing.rework().getId();
        lot.complete(request.goodQuantity(), nextProcessId);
        lotRepository.saveOrConflict(lot);
        if (nextProcessId == null && request.goodQuantity() > 0) {
            stockRepository.increaseOrThrow(lot.getItemId(), request.goodQuantity(), now);
            stockHistoryRepository.save(StockHistoryEntity.createForLot(
                    lot.getItemId(),
                    (long) request.goodQuantity(),
                    StockReasonEnum.PRODUCE,
                    lot.getId(),
                    lot.getLotNumber(),
                    now));
        }
        return LotResponse.of(lot, itemRepository.get(lot.getItemId()), routing);
    }

    /** 자재 하나를 차감하고 품목의 선택 정책 순서로 원료 LOT 을 써서 투입 기록 추가 */
    private void consume(LotEntity lot, MaterialRequirement requirement, String workerName, Instant now) {
        ItemEntity material = requirement.material();
        stockRepository.decreaseOrThrow(material, requirement.required(), now);
        stockHistoryRepository.save(StockHistoryEntity.createForLot(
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
                .forEach(usage -> lotMaterialInputRepository.save(LotMaterialInputEntity.create(
                        lot, usage.materialLot().getId(), usage.quantity(), workerName, now)));
    }

    /** 검사 공정이면 품질 기준으로 판정해 기록, 다른 공정은 합격으로 본다 */
    private boolean inspect(LotEntity lot, ProcessEntity process, LotCompleteRequest request, Instant now) {
        if (!process.isInspection()) {
            return true;
        }
        if (!request.hasInspectionValues()) {
            throw new ClientErrorException(ClientErrorCode.INSPECTION_VALUE_REQUIRED);
        }
        boolean passed = qualitySpecRepository
                .getByItemId(lot.getItemId())
                .accepts(request.viscosity(), request.colorDifference());
        lotInspectionRepository.save(request.toInspection(lot.getId(), passed, now));
        return passed;
    }

    private Routing routing() {
        return new Routing(processRepository.findAllByOrderBySequenceAsc(), equipmentRepository.findAll());
    }
}
