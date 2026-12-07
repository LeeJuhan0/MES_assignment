package com.minimes.master.domain;

import com.minimes.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공정 엔티티, 순서가 있는 기준정보 */
@Entity
@AggregateRoot
@Table(name = "process")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProcessEntity {

    private static final String INSPECTION_CODE = "INSPECTION";
    private static final String REWORK_CODE = "TINTING";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true)
    private Integer sequence;

    /** 측정값을 받아 판정하는 검사 공정인지 확인 */
    public boolean isInspection() {
        return INSPECTION_CODE.equals(code);
    }

    /** 검사 불합격 LOT 이 돌아오는 재작업 공정인지 확인 */
    public boolean isRework() {
        return REWORK_CODE.equals(code);
    }
}
