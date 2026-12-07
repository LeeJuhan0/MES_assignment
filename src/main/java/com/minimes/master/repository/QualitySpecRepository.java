package com.minimes.master.repository;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.master.domain.QualitySpecEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** 품질 기준 조회 */
public interface QualitySpecRepository extends JpaRepository<QualitySpecEntity, Long> {

    /** 완제품의 품질 기준 조회 */
    Optional<QualitySpecEntity> findByItemId(Long itemId);

    /** 완제품의 품질 기준 조회, 없으면 404 */
    default QualitySpecEntity getByItemId(Long itemId) {
        return findByItemId(itemId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.QUALITY_SPEC_NOT_FOUND));
    }
}
