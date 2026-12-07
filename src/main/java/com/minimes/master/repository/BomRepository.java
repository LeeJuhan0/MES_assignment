package com.minimes.master.repository;

import com.minimes.master.domain.BomEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 소요 자재 조회 */
public interface BomRepository extends JpaRepository<BomEntity, Long> {

    /** 완제품의 소요 자재 조회 */
    List<BomEntity> findAllByProductItemId(Long productItemId);
}
