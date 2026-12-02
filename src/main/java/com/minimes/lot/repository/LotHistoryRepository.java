package com.minimes.lot.repository;

import com.minimes.lot.domain.LotHistoryModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** LOT 이력 추가와 조회 */
public interface LotHistoryRepository extends JpaRepository<LotHistoryModel, Long> {

    /** LOT 의 이력 조회, 발생 순 */
    List<LotHistoryModel> findAllByLotIdOrderByIdAsc(Long lotId);
}
