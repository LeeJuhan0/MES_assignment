package com.minimes.master.domain;

/** 공정에 투입할 자재와 필요 수량 */
public record MaterialRequirement(Long processId, ItemEntity material, long required) {}
