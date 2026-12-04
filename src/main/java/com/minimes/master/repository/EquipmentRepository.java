package com.minimes.master.repository;

import com.minimes.master.domain.EquipmentModel;
import org.springframework.data.jpa.repository.JpaRepository;

/** 설비 조회 */
public interface EquipmentRepository extends JpaRepository<EquipmentModel, Long> {}
