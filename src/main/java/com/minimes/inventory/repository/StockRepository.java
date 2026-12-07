package com.minimes.inventory.repository;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.inventory.domain.StockEntity;
import com.minimes.master.domain.ItemEntity;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 현재고 조회와 수량 변경 */
public interface StockRepository extends JpaRepository<StockEntity, Long> {

    /** 현재고 전체 조회, 품목 식별자 오름차순 */
    List<StockEntity> findAllByOrderByItemIdAsc();

    /** 품목의 현재고 조회 */
    Optional<StockEntity> findByItemId(Long itemId);

    /** 현재고 증가, UPDATE 한 문장, 바뀐 행 수 반환 */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update StockEntity s set s.quantity = s.quantity + :quantity, s.updatedAt = :now where s.itemId = :itemId")
    int increase(@Param("itemId") Long itemId, @Param("quantity") Long quantity, @Param("now") Instant now);

    /** 현재고가 충분할 때만 차감, UPDATE 한 문장, 바뀐 행 수 반환 */
    @Modifying(flushAutomatically = true)
    @Query("update StockEntity s set s.quantity = s.quantity - :quantity, s.updatedAt = :now"
            + " where s.itemId = :itemId and s.quantity >= :quantity")
    int decrease(@Param("itemId") Long itemId, @Param("quantity") Long quantity, @Param("now") Instant now);

    /** 품목의 현재고 조회, 없으면 404 */
    default StockEntity getByItemId(Long itemId) {
        return findByItemId(itemId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.STOCK_NOT_FOUND));
    }

    /** 현재고 증가, 현재고 행이 없으면 404 */
    default void increaseOrThrow(Long itemId, long quantity, Instant now) {
        if (increase(itemId, quantity, now) == 0) {
            throw new ClientErrorException(ClientErrorCode.STOCK_NOT_FOUND);
        }
    }

    /** 현재고 차감, 부족하면 409 */
    default void decreaseOrThrow(ItemEntity material, long quantity, Instant now) {
        if (decrease(material.getId(), quantity, now) == 0) {
            throw new ClientErrorException(
                    ClientErrorCode.INSUFFICIENT_STOCK,
                    List.of(Map.of(
                            "itemId", material.getId(),
                            "itemName", material.getName(),
                            "unit", material.getUnit(),
                            "required", quantity,
                            "available", getByItemId(material.getId()).getQuantity())));
        }
    }
}
