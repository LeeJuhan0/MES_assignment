package com.minimes.master.repository;

import com.minimes.master.domain.ProcessModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 공정 조회 */
public interface ProcessRepository extends JpaRepository<ProcessModel, Long> {

    /** 공정 전체 조회, 순서 오름차순 */
    List<ProcessModel> findAllByOrderBySequenceAsc();
}
