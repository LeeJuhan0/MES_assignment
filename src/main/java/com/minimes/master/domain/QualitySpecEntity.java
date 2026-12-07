package com.minimes.master.domain;

import com.minimes.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 완제품 품질 기준 엔티티, 점도 범위와 색차 상한 */
@Entity
@AggregateRoot
@Table(name = "quality_spec")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QualitySpecEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long itemId;

    @Column(nullable = false, precision = 6, scale = 1)
    private BigDecimal viscosityMin;

    @Column(nullable = false, precision = 6, scale = 1)
    private BigDecimal viscosityMax;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal colorDifferenceMax;

    /** 측정값이 기준 안인지 판정 */
    public boolean accepts(BigDecimal viscosity, BigDecimal colorDifference) {
        return viscosity.compareTo(viscosityMin) >= 0
                && viscosity.compareTo(viscosityMax) <= 0
                && colorDifference.compareTo(colorDifferenceMax) <= 0;
    }
}
