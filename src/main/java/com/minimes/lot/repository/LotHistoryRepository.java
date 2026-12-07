package com.minimes.lot.repository;

import com.minimes.lot.domain.LotHistoryEntity;
import java.util.List;
import org.springframework.data.repository.Repository;

/** LOT 이력 조회, 저장은 LotEntity 가 한다 */
public interface LotHistoryRepository extends Repository<LotHistoryEntity, Long> {

    /** LOT 의 이력 조회, 발생 순 */
    List<LotHistoryEntity> findAllByLotIdOrderByIdAsc(Long lotId);
}
