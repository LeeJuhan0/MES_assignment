package com.minimes.lot.dto.response;

import com.minimes.lot.domain.LotModel;
import com.minimes.master.domain.ProcessModel;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 공정별 LOT 수 응답 */
public record LotCountResponse(Long processId, long count) {

    /** 공정마다 LOT 수를 세고 LOT 이 없는 공정은 0 */
    public static List<LotCountResponse> listOf(List<ProcessModel> processes, List<LotModel> lots) {
        Map<Long, Long> counts =
                lots.stream().collect(Collectors.groupingBy(LotModel::getProcessId, Collectors.counting()));
        return processes.stream()
                .map(process -> new LotCountResponse(process.getId(), counts.getOrDefault(process.getId(), 0L)))
                .toList();
    }
}
