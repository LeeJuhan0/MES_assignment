package com.minimes.workorder.domain;

import com.minimes.core.domain.AggregateRoot;
import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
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

/** 작업지시 엔티티, 진행률은 LOT 에서 계산 */
@Entity
@AggregateRoot
@Table(name = "work_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkOrderEntity {

    private static final int MAX_QUANTITY = 100_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String orderNumber;

    @Column(nullable = false)
    private Long itemId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private Instant createdAt;

    /** 발행 수량이 1 이상 상한 이하인지 확인 */
    public static void verifyQuantity(int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new ClientErrorException(ClientErrorCode.INVALID_QUANTITY);
        }
    }

    /** 발행 날짜와 일련번호로 작업지시 번호 생성 */
    public static String numberOf(LocalDate date, long sequence) {
        return "WO-%s-%03d".formatted(date.format(DateTimeFormatter.BASIC_ISO_DATE), sequence);
    }

    /** 작업지시 생성 */
    public static WorkOrderEntity create(
            String orderNumber, Long itemId, Integer quantity, LocalDate dueDate, Instant createdAt) {
        verifyQuantity(quantity);
        WorkOrderEntity workOrder = new WorkOrderEntity();
        workOrder.orderNumber = orderNumber;
        workOrder.itemId = itemId;
        workOrder.quantity = quantity;
        workOrder.dueDate = dueDate;
        workOrder.createdAt = createdAt;
        return workOrder;
    }
}
