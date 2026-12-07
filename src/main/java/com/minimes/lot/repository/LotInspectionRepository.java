package com.minimes.lot.repository;

import com.minimes.lot.domain.LotInspectionEntity;
import java.util.List;
import org.springframework.data.repository.Repository;

/** LOT 검사 기록 조회, 저장은 LotEntity 가 한다 */
public interface LotInspectionRepository extends Repository<LotInspectionEntity, Long> {

    /** LOT 의 검사 기록 조회, 검사 순 */
    List<LotInspectionEntity> findAllByLotIdOrderByIdAsc(Long lotId);
}
