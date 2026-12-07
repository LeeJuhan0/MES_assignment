package com.minimes.lot.repository;

import com.minimes.lot.domain.LotInspectionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** LOT 검사 기록 저장과 조회 */
public interface LotInspectionRepository extends JpaRepository<LotInspectionEntity, Long> {

    /** LOT 의 검사 기록 조회, 검사 순 */
    List<LotInspectionEntity> findAllByLotIdOrderByIdAsc(Long lotId);
}
