package com.minimes.workorder.service;

import com.minimes.inventory.repository.StockRepository;
import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotSummary;
import com.minimes.lot.repository.LotRepository;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.MaterialRequirement;
import com.minimes.master.domain.ProcessEntity;
import com.minimes.master.domain.Recipe;
import com.minimes.master.repository.BomRepository;
import com.minimes.master.repository.ItemRepository;
import com.minimes.master.repository.ProcessRepository;
import com.minimes.workorder.domain.WorkOrderEntity;
import com.minimes.workorder.dto.response.MaterialCheckResponse;
import com.minimes.workorder.dto.response.WorkOrderResponse;
import com.minimes.workorder.repository.WorkOrderRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 작업지시 목록과 발행 전 자재 확인 조회 유스케이스 */
@Service
@RequiredArgsConstructor
public class WorkOrderQueryService {

    private final WorkOrderRepository workOrderRepository;
    private final LotRepository lotRepository;
    private final StockRepository stockRepository;
    private final ItemRepository itemRepository;
    private final ProcessRepository processRepository;
    private final BomRepository bomRepository;

    /** 작업지시 목록과 LOT 집계 조회, 최근 발행 순 */
    @Transactional(readOnly = true)
    public List<WorkOrderResponse> getWorkOrders() {
        List<WorkOrderEntity> workOrders = workOrderRepository.findAllByOrderByIdDesc();
        Map<Long, ItemEntity> items =
                itemRepository.findAll().stream().collect(Collectors.toMap(ItemEntity::getId, Function.identity()));
        List<ProcessEntity> processes = processRepository.findAllByOrderBySequenceAsc();
        Map<Long, List<LotEntity>> lots =
                lotRepository
                        .findAllByWorkOrderIdInOrderByIdAsc(
                                workOrders.stream().map(WorkOrderEntity::getId).toList())
                        .stream()
                        .collect(Collectors.groupingBy(LotEntity::getWorkOrderId));
        return workOrders.stream()
                .map(workOrder -> WorkOrderResponse.of(
                        workOrder,
                        items.get(workOrder.getItemId()),
                        LotSummary.of(lots.getOrDefault(workOrder.getId(), List.of()), processes)))
                .toList();
    }

    /** 발행 수량에 필요한 자재를 자재별로 합쳐 현재고와 비교, 자재 식별자 오름차순 */
    @Transactional(readOnly = true)
    public List<MaterialCheckResponse> checkMaterials(Long itemId, Integer quantity) {
        WorkOrderEntity.verifyQuantity(quantity);
        ItemEntity product = itemRepository.getProduct(itemId);
        Map<ItemEntity, Long> required = Recipe.of(
                        bomRepository.findAllByProductItemId(product.getId()), itemRepository.findAll())
                .requirements(quantity)
                .stream()
                .collect(Collectors.groupingBy(
                        MaterialRequirement::material, Collectors.summingLong(MaterialRequirement::required)));
        return required.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().getId()))
                .map(entry -> MaterialCheckResponse.of(
                        entry.getKey(),
                        entry.getValue(),
                        stockRepository.getByItemId(entry.getKey().getId()).getQuantity()))
                .toList();
    }
}
