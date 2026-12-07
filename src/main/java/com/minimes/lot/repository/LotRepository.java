package com.minimes.lot.repository;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.lot.domain.LotEntity;
import com.minimes.lot.domain.LotStatusEnum;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

/** LOT 저장과 조회 */
public interface LotRepository extends JpaRepository<LotEntity, Long> {

    /** LOT 번호 시퀀스의 다음 값 */
    @Query(value = "select nextval('lot_number_seq')", nativeQuery = true)
    long nextNumber();

    /** 작업지시들의 LOT 조회, 식별자 오름차순 */
    List<LotEntity> findAllByWorkOrderIdInOrderByIdAsc(Collection<Long> workOrderIds);

    /** 번호로 LOT 조회 */
    Optional<LotEntity> findByLotNumber(String lotNumber);

    /** 공정에 있는 주어진 상태의 LOT 조회, 식별자 오름차순 */
    List<LotEntity> findAllByProcessIdAndStatusInOrderByIdAsc(Long processId, Collection<LotStatusEnum> statuses);

    /** 주어진 상태의 LOT 전체 조회 */
    List<LotEntity> findAllByStatusIn(Collection<LotStatusEnum> statuses);

    /** 최근 만든 LOT 100건 조회 */
    List<LotEntity> findTop100ByOrderByIdDesc();

    /** LOT 단건 조회, 없으면 404 */
    default LotEntity get(Long lotId) {
        return findById(lotId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.LOT_NOT_FOUND));
    }

    /** 번호로 LOT 조회, 없으면 404 */
    default LotEntity getByLotNumber(String lotNumber) {
        return findByLotNumber(lotNumber).orElseThrow(() -> new ClientErrorException(ClientErrorCode.LOT_NOT_FOUND));
    }

    /** 전이한 LOT 을 바로 반영, 다른 요청이 먼저 바꿨으면 409 */
    default void saveOrConflict(LotEntity lot) {
        try {
            saveAndFlush(lot);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new ClientErrorException(ClientErrorCode.LOT_CONFLICT);
        }
    }
}
