package com.minimes.core.response;

import java.util.List;

/** 목록 응답 데이터, 항목과 페이지 정보 */
public record ListData<T>(List<T> items, Page page) {

    /** 다음 페이지 유무와 커서 */
    public record Page(boolean hasNext, String nextCursor) {}

    /** 다음 페이지 없는 목록 생성 */
    public static <T> ListData<T> of(List<T> items) {
        return new ListData<>(items, new Page(false, null));
    }
}
