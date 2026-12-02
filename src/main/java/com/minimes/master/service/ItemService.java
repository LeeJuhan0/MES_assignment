package com.minimes.master.service;

import com.minimes.master.dto.response.ItemResponse;
import com.minimes.master.repository.ItemRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 품목 조회 유스케이스 */
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    /** 품목 목록 조회, 식별자 오름차순 */
    @Transactional(readOnly = true)
    public List<ItemResponse> getItems() {
        return itemRepository.findAll(Sort.by("id")).stream()
                .map(ItemResponse::from)
                .toList();
    }
}
