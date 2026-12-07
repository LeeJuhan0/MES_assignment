package com.minimes.master.repository;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.master.domain.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** 품목 조회 */
public interface ItemRepository extends JpaRepository<ItemEntity, Long> {

    /** 품목 단건 조회, 없으면 404 */
    default ItemEntity get(Long itemId) {
        return findById(itemId).orElseThrow(() -> new ClientErrorException(ClientErrorCode.ITEM_NOT_FOUND));
    }

    /** 완제품 단건 조회, 없거나 자재면 404 */
    default ItemEntity getProduct(Long itemId) {
        ItemEntity item = get(itemId);
        if (item.isRaw()) {
            throw new ClientErrorException(ClientErrorCode.ITEM_NOT_FOUND);
        }
        return item;
    }
}
