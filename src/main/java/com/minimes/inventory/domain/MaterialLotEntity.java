package com.minimes.inventory.domain;

import com.minimes.core.domain.AggregateRoot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 원료 LOT 엔티티, 입고 단위 묶음과 남은 수량 */
@Entity
@AggregateRoot
@Table(name = "material_lot")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaterialLotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String lotNumber;

    @Column(nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private Long quantity;

    @Column(nullable = false)
    private Long remainingQuantity;

    @Column(nullable = false)
    private Instant receivedAt;

    @Column
    private LocalDate expiresOn;

    /** 입고 날짜와 일련번호로 원료 LOT 번호 생성 */
    public static String numberOf(LocalDate date, long sequence) {
        return "RM-%s-%03d".formatted(date.format(DateTimeFormatter.BASIC_ISO_DATE), sequence);
    }

    /** 입고 수량 전부가 남은 원료 LOT 생성 */
    public static MaterialLotEntity create(
            String lotNumber, Long itemId, Long quantity, Instant receivedAt, LocalDate expiresOn) {
        MaterialLotEntity materialLot = new MaterialLotEntity();
        materialLot.lotNumber = lotNumber;
        materialLot.itemId = itemId;
        materialLot.quantity = quantity;
        materialLot.remainingQuantity = quantity;
        materialLot.receivedAt = receivedAt;
        materialLot.expiresOn = expiresOn;
        return materialLot;
    }

    /** 남은 수량 차감 */
    public void consume(long quantity) {
        this.remainingQuantity -= quantity;
    }
}
