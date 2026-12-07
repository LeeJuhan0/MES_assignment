package com.minimes.master.dto.response;

import com.minimes.master.domain.ProcessEntity;

/** 공정 응답 */
public record ProcessResponse(Long id, String code, String name, Integer sequence) {

    /** 엔티티에서 응답 생성 */
    public static ProcessResponse from(ProcessEntity process) {
        return new ProcessResponse(process.getId(), process.getCode(), process.getName(), process.getSequence());
    }
}
