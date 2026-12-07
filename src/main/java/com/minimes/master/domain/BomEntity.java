package com.minimes.master.domain;

import com.minimes.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 소요 자재 엔티티, 완제품 한 개당 공정별 자재량 */
@Entity
@AggregateRoot
@Table(name = "bom")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long productItemId;

    @Column(nullable = false)
    private Long processId;

    @Column(nullable = false)
    private Long materialItemId;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantityPerUnit;

    /** 완제품 수량에 필요한 자재 수량, 올림 */
    public long requiredFor(long quantity) {
        return quantityPerUnit
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(0, RoundingMode.CEILING)
                .longValueExact();
    }
}
