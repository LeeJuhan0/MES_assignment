package com.minimes.workorder.repository;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.workorder.domain.WorkOrderEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** 작업지시 저장과 조회 */
public interface WorkOrderRepository extends JpaRepository<WorkOrderEntity, Long> {

    /** 작업지시 번호 시퀀스의 다음 값 */
    @Query(value = "select nextval('work_order_number_seq')", nativeQuery = true)
    long nextNumber();

    /** 작업지시 전체 조회, 최근 발행 순 */
    List<WorkOrderEntity> findAllByOrderByIdDesc();

    /** 작업지시 단건 조회, 없으면 404 */
    default WorkOrderEntity get(Long workOrderId) {
        return findById(workOrderId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.WORK_ORDER_NOT_FOUND));
    }
}
