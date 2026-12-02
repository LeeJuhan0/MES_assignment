package com.minimes.master.repository;

import com.minimes.master.domain.BomModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 소요 자재 조회 */
public interface BomRepository extends JpaRepository<BomModel, Long> {

    /** 완제품의 소요 자재 조회 */
    List<BomModel> findAllByProductItemId(Long productItemId);
}
