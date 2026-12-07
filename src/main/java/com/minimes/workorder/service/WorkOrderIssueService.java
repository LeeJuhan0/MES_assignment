package com.minimes.workorder.service;

import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotHistoryEntity;
import com.minimes.lot.domain.LotSummary;
import com.minimes.lot.repository.LotHistoryRepository;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ProcessEntity;
import com.minimes.master.repository.ItemRepository;
import com.minimes.master.repository.ProcessRepository;
import com.minimes.workorder.domain.WorkOrderEntity;
import com.minimes.workorder.dto.request.WorkOrderCancelRequest;
import com.minimes.workorder.dto.request.WorkOrderCreateRequest;
import com.minimes.workorder.dto.response.WorkOrderResponse;
import com.minimes.workorder.repository.WorkOrderRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 작업지시 발행과 발행 취소 유스케이스 */
@Service
@RequiredArgsConstructor
public class WorkOrderIssueService {

    private final WorkOrderRepository workOrderRepository;
    private final LotRepository lotRepository;
    private final LotHistoryRepository lotHistoryRepository;
    private final ItemRepository itemRepository;
    private final ProcessRepository processRepository;
    private final Clock clock;

    /** 작업지시를 만들고 LOT 크기로 나눈 첫 공정 대기 LOT 과 생성 이력을 한 트랜잭션으로 */
    @Transactional
    public WorkOrderResponse create(WorkOrderCreateRequest request) {
        WorkOrderEntity.verifyQuantity(request.quantity());
        ItemEntity product = itemRepository.getProduct(request.itemId());
        List<ProcessEntity> processes = processRepository.findAllByOrderBySequenceAsc();
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);
        WorkOrderEntity workOrder = workOrderRepository.save(
                request.toWorkOrder(WorkOrderEntity.numberOf(today, workOrderRepository.nextNumber()), now));
        List<LotEntity> lots = product.splitIntoLots(request.quantity()).stream()
                .map(lotQuantity -> lotRepository.save(LotEntity.create(
                        LotEntity.numberOf(today, lotRepository.nextNumber()),
                        workOrder.getId(),
                        workOrder.getOrderNumber(),
                        product.getId(),
                        lotQuantity,
                        processes.getFirst().getId())))
                .toList();
        lots.forEach(lot -> lotHistoryRepository.save(LotHistoryEntity.createCreated(lot, request.workerName(), now)));
        return WorkOrderResponse.of(workOrder, product, LotSummary.of(lots, processes));
    }

    /** 모든 LOT 이 첫 공정 대기일 때만 취소하고 취소 이력을 남긴다 */
    @Transactional
    public WorkOrderResponse cancel(Long workOrderId, WorkOrderCancelRequest request) {
        WorkOrderEntity workOrder = workOrderRepository.get(workOrderId);
        List<ProcessEntity> processes = processRepository.findAllByOrderBySequenceAsc();
        List<LotEntity> lots = lotRepository.findAllByWorkOrderIdInOrderByIdAsc(List.of(workOrderId));
        Instant now = clock.instant();
        lots.forEach(lot -> {
            lot.cancel(processes.getFirst().getId());
            lotRepository.saveOrConflict(lot);
            lotHistoryRepository.save(LotHistoryEntity.createCancelled(lot, request.workerName(), now));
        });
        return WorkOrderResponse.of(
                workOrder, itemRepository.get(workOrder.getItemId()), LotSummary.of(lots, processes));
    }
}
