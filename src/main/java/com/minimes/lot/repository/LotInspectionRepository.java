package com.minimes.lot.repository;

import com.minimes.lot.domain.LotInspectionModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** LOT 검사 기록 저장과 조회 */
public interface LotInspectionRepository extends JpaRepository<LotInspectionModel, Long> {

    /** LOT 의 검사 기록 조회, 검사 순 */
    List<LotInspectionModel> findAllByLotIdOrderByIdAsc(Long lotId);
}
