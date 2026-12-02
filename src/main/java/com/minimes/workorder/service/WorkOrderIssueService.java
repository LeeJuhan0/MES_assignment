package com.minimes.workorder.service;

import com.minimes.lot.domain.LotHistoryModel;
import com.minimes.lot.domain.LotModel;
import com.minimes.lot.domain.LotSummary;
import com.minimes.lot.repository.LotHistoryRepository;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemModel;
import com.minimes.master.domain.ProcessModel;
import com.minimes.master.repository.ItemRepository;
import com.minimes.master.repository.ProcessRepository;
import com.minimes.workorder.domain.WorkOrderModel;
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

/** 작업지시 발행 유스케이스 */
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
        WorkOrderModel.verifyQuantity(request.quantity());
        ItemModel product = itemRepository.getProduct(request.itemId());
        List<ProcessModel> processes = processRepository.findAllByOrderBySequenceAsc();
        Instant now = clock.instant();
        LocalDate today = LocalDate.now(clock);
        WorkOrderModel workOrder = workOrderRepository.save(
                request.toWorkOrder(WorkOrderModel.numberOf(today, workOrderRepository.nextNumber()), now));
        List<LotModel> lots = product.splitIntoLots(request.quantity()).stream()
                .map(lotQuantity -> lotRepository.save(LotModel.create(
                        LotModel.numberOf(today, lotRepository.nextNumber()),
                        workOrder.getId(),
                        workOrder.getOrderNumber(),
                        product.getId(),
                        lotQuantity,
                        processes.getFirst().getId())))
                .toList();
        lots.forEach(lot -> lotHistoryRepository.save(LotHistoryModel.createCreated(lot, request.workerName(), now)));
        return WorkOrderResponse.of(workOrder, product, LotSummary.of(lots, processes));
    }
}
