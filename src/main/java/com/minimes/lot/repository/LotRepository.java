package com.minimes.lot.repository;

import com.minimes.core.exception.DomainException;
import com.minimes.core.exception.ErrorCode;
import com.minimes.lot.domain.LotModel;
import com.minimes.lot.domain.LotStatusEnum;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** LOT 저장과 조회 */
public interface LotRepository extends JpaRepository<LotModel, Long> {

    /** LOT 번호 시퀀스의 다음 값 */
    @Query(value = "select nextval('lot_number_seq')", nativeQuery = true)
    long nextNumber();

    /** 작업지시들의 LOT 조회, 식별자 오름차순 */
    List<LotModel> findAllByWorkOrderIdInOrderByIdAsc(Collection<Long> workOrderIds);

    /** 번호로 LOT 조회 */
    Optional<LotModel> findByLotNumber(String lotNumber);

    /** 공정에 있는 주어진 상태의 LOT 조회, 식별자 오름차순 */
    List<LotModel> findAllByProcessIdAndStatusInOrderByIdAsc(Long processId, Collection<LotStatusEnum> statuses);

    /** 주어진 상태의 LOT 전체 조회 */
    List<LotModel> findAllByStatusIn(Collection<LotStatusEnum> statuses);

    /** 최근 만든 LOT 100건 조회 */
    List<LotModel> findTop100ByOrderByIdDesc();

    /** LOT 단건 조회, 없으면 404 */
    default LotModel get(Long lotId) {
        return findById(lotId).orElseThrow(() -> new DomainException(ErrorCode.LOT_NOT_FOUND));
    }

    /** 번호로 LOT 조회, 없으면 404 */
    default LotModel getByLotNumber(String lotNumber) {
        return findByLotNumber(lotNumber).orElseThrow(() -> new DomainException(ErrorCode.LOT_NOT_FOUND));
    }

    /** 전이한 LOT 을 바로 반영, 다른 요청이 먼저 바꿨으면 409 */
    default void saveOrConflict(LotModel lot) {
        try {
            saveAndFlush(lot);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new DomainException(ErrorCode.LOT_CONFLICT);
        }
    }
}
