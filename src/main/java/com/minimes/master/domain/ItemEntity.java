package com.minimes.master.domain;

import com.minimes.core.domain.AggregateRoot;
import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 품목 엔티티, 자재와 완제품 기준정보 */
@Entity
@AggregateRoot
@Table(name = "item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemTypeEnum type;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column
    private Integer lotSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PickPolicyEnum pickPolicy;

    /** 입고할 수 있는 자재인지 확인 */
    public boolean isRaw() {
        return type == ItemTypeEnum.RAW;
    }

    /** 수량을 LOT 크기씩 나누고 마지막은 남은 수량 */
    public List<Integer> splitIntoLots(int quantity) {
        List<Integer> quantities = new ArrayList<>();
        for (int rest = quantity; rest > 0; rest -= lotSize) {
            quantities.add(Math.min(rest, lotSize));
        }
        return quantities;
    }

    /** 자재가 아니면 입고를 거부 */
    public void verifyReceivable() {
        if (!isRaw()) {
            throw new ClientErrorException(ClientErrorCode.NOT_RECEIVABLE_ITEM);
        }
    }
}
