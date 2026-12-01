package com.minimes.inventory.domain;

/** 재고 변동 사유, 입고와 차감과 완제품 입고 */
public enum StockReasonEnum {
    RECEIPT,
    CONSUME,
    PRODUCE
}
