package com.minimes.lot.repository;

import com.minimes.lot.domain.LotMaterialInputEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 원료 투입 기록 저장과 조회 */
public interface LotMaterialInputRepository extends JpaRepository<LotMaterialInputEntity, Long> {

    /** LOT 의 원료 투입 기록 조회, 투입 순 */
    List<LotMaterialInputEntity> findAllByLotIdOrderByIdAsc(Long lotId);
}
