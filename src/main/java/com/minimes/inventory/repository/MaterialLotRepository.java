package com.minimes.inventory.repository;

import com.minimes.inventory.domain.MaterialLotModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** 원료 LOT 저장과 조회 */
public interface MaterialLotRepository extends JpaRepository<MaterialLotModel, Long> {

    /** 원료 LOT 번호 시퀀스의 다음 값 */
    @Query(value = "select nextval('material_lot_number_seq')", nativeQuery = true)
    long nextNumber();

    /** 품목의 남은 원료 LOT 조회, 입고 순 */
    List<MaterialLotModel> findAllByItemIdAndRemainingQuantityGreaterThanOrderByIdAsc(Long itemId, Long quantity);
}
