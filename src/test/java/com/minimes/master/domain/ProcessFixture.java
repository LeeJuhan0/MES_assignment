package com.minimes.master.domain;

import java.util.List;
import org.springframework.test.util.ReflectionTestUtils;

/** 테스트용 공정과 설비 엔티티 생성 */
public final class ProcessFixture {

    public static final Long WEIGHING = 1L;
    public static final Long DISPERSION = 2L;
    public static final Long TINTING = 5L;
    public static final Long INSPECTION = 3L;
    public static final Long FILLING = 4L;

    private ProcessFixture() {}

    /** 계량, 분산, 조색, 검사, 충전 순서의 공정과 공정마다 설비 하나 */
    public static Routing routing() {
        return new Routing(
                List.of(
                        process(WEIGHING, "WEIGHING", 1),
                        process(DISPERSION, "DISPERSION", 2),
                        process(TINTING, "TINTING", 3),
                        process(INSPECTION, "INSPECTION", 4),
                        process(FILLING, "FILLING", 5)),
                List.of(equipment(1L, WEIGHING), equipment(2L, DISPERSION), equipment(4L, TINTING)));
    }

    public static ProcessEntity process(Long id, String code, int sequence) {
        ProcessEntity process = new ProcessEntity();
        ReflectionTestUtils.setField(process, "id", id);
        ReflectionTestUtils.setField(process, "code", code);
        ReflectionTestUtils.setField(process, "name", code);
        ReflectionTestUtils.setField(process, "sequence", sequence);
        return process;
    }

    public static EquipmentEntity equipment(Long id, Long processId) {
        EquipmentEntity equipment = new EquipmentEntity();
        ReflectionTestUtils.setField(equipment, "id", id);
        ReflectionTestUtils.setField(equipment, "code", "EQ-" + id);
        ReflectionTestUtils.setField(equipment, "name", "설비 " + id);
        ReflectionTestUtils.setField(equipment, "processId", processId);
        return equipment;
    }
}
