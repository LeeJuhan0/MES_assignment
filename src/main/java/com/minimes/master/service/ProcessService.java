package com.minimes.master.service;

import com.minimes.master.dto.response.EquipmentResponse;
import com.minimes.master.dto.response.ProcessResponse;
import com.minimes.master.repository.EquipmentRepository;
import com.minimes.master.repository.ProcessRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 공정과 설비 조회 유스케이스 */
@Service
@RequiredArgsConstructor
public class ProcessService {

    private final ProcessRepository processRepository;
    private final EquipmentRepository equipmentRepository;

    /** 공정 목록 조회, 순서 오름차순 */
    @Transactional(readOnly = true)
    public List<ProcessResponse> getProcesses() {
        return processRepository.findAllByOrderBySequenceAsc().stream()
                .map(ProcessResponse::from)
                .toList();
    }

    /** 설비 목록 조회, 식별자 오름차순 */
    @Transactional(readOnly = true)
    public List<EquipmentResponse> getEquipments() {
        return equipmentRepository.findAll(Sort.by("id")).stream()
                .map(EquipmentResponse::from)
                .toList();
    }
}
