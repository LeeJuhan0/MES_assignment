package com.minimes.inventory.repository;

import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.MaterialUsage;
import com.minimes.inventory.domain.StockHistoryEntity;
import com.minimes.inventory.policy.MaterialPickPolicies;
import com.minimes.master.domain.ItemEntity;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** 재고 장부, 현재고 변경과 이력 추가와 원료 LOT 변경을 항상 함께 하는 유일한 쓰기 경로 */
@Repository
@RequiredArgsConstructor
public class StockLedger {

    private final StockRepository stockRepository;
    private final StockHistoryRepository stockHistoryRepository;
    private final MaterialLotRepository materialLotRepository;
    private final MaterialPickPolicies materialPickPolicies;

    /** 자재 입고, 현재고 증가와 입고 이력과 원료 LOT 생성 */
    public void receive(ItemEntity material, long quantity, LocalDate expiresOn, LocalDate today, Instant now) {
        StockHistoryEntity history = StockHistoryEntity.createReceipt(material.getId(), quantity, now);
        stockRepository.increaseOrThrow(material.getId(), quantity, now);
        stockHistoryRepository.save(history);
        materialLotRepository.save(MaterialLotEntity.create(
                MaterialLotEntity.numberOf(today, materialLotRepository.nextNumber()),
                material.getId(),
                quantity,
                now,
                expiresOn));
    }

    /** 공정 투입, 현재고 차감과 투입 이력을 남기고 품목의 선택 정책 순서로 쓴 원료 LOT 반환 */
    public List<MaterialUsage> consume(ItemEntity material, long quantity, Long lotId, String lotNumber, Instant now) {
        StockHistoryEntity history =
                StockHistoryEntity.createConsumed(material.getId(), quantity, lotId, lotNumber, now);
        stockRepository.decreaseOrThrow(material, quantity, now);
        stockHistoryRepository.save(history);
        // ponytail: 현재고 행 갱신이 같은 품목의 차감을 줄 세워서 원료 LOT 은 따로 잠그지 않음
        return materialPickPolicies
                .arrange(
                        material,
                        materialLotRepository.findAllByItemIdAndRemainingQuantityGreaterThanOrderByIdAsc(
                                material.getId(), 0L))
                .allocate(quantity);
    }

    /** 완제품 입고, 현재고 증가와 생산 이력 */
    public void produce(Long itemId, long quantity, Long lotId, String lotNumber, Instant now) {
        StockHistoryEntity history = StockHistoryEntity.createProduced(itemId, quantity, lotId, lotNumber, now);
        stockRepository.increaseOrThrow(itemId, quantity, now);
        stockHistoryRepository.save(history);
    }
}
