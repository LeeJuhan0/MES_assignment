package com.minimes.inventory.service;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.StockHistoryEntity;
import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.inventory.dto.response.StockHistoryResponse;
import com.minimes.inventory.dto.response.StockResponse;
import com.minimes.inventory.repository.MaterialLotRepository;
import com.minimes.inventory.repository.StockHistoryRepository;
import com.minimes.inventory.repository.StockRepository;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.repository.ItemRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 조회와 입고 유스케이스 */
@Service
@RequiredArgsConstructor
public class StockService {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final MaterialLotRepository materialLotRepository;
    private final ItemRepository itemRepository;
    private final Clock clock;

    /** 품목별 현재고 목록 조회, 품목 식별자 오름차순 */
    @Transactional(readOnly = true)
    public List<StockResponse> getStocks() {
        Map<Long, ItemEntity> items =
                itemRepository.findAll().stream().collect(Collectors.toMap(ItemEntity::getId, Function.identity()));
        return stockRepository.findAllByOrderByItemIdAsc().stream()
                .map(stock -> StockResponse.of(stock, items.get(stock.getItemId())))
                .toList();
    }

    /** 품목의 최근 재고 변동 이력 조회, 없는 품목이면 404 */
    @Transactional(readOnly = true)
    public List<StockHistoryResponse> getHistories(Long itemId) {
        itemRepository.get(itemId);
        return stockHistoryRepository.findTop50ByItemIdOrderByIdDesc(itemId).stream()
                .map(StockHistoryResponse::from)
                .toList();
    }

    /** 자재 입고, 현재고 증가와 이력 추가와 원료 LOT 생성을 한 트랜잭션으로 */
    @Transactional
    public StockResponse receive(Long itemId, StockReceiptRequest request) {
        ItemEntity item = itemRepository.get(itemId);
        item.verifyReceivable();

        Instant now = clock.instant();
        StockHistoryEntity history = request.toHistory(itemId, now);
        stockRepository.increaseOrThrow(itemId, request.quantity(), now);
        stockHistoryRepository.save(history);

        String lotNumber = MaterialLotEntity.numberOf(LocalDate.now(clock), materialLotRepository.nextNumber());
        materialLotRepository.save(request.toMaterialLot(lotNumber, itemId, now));
        return StockResponse.of(stockRepository.getByItemId(itemId), item);
    }
}
