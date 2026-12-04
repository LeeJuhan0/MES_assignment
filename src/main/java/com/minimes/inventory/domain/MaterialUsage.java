package com.minimes.inventory.domain;

/** 차감에 쓴 원료 LOT 과 수량 */
public record MaterialUsage(MaterialLotModel materialLot, long quantity) {}
