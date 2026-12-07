package com.minimes.inventory.repository;

import com.minimes.inventory.domain.StockHistoryEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 재고 변동 이력 추가와 조회 */
public interface StockHistoryRepository extends JpaRepository<StockHistoryEntity, Long> {

    /** 품목의 최근 변동 이력 50건 */
    List<StockHistoryEntity> findTop50ByItemIdOrderByIdDesc(Long itemId);
}
