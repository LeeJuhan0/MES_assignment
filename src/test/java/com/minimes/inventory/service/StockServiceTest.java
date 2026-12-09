package com.minimes.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.inventory.domain.MaterialLotEntity;
import com.minimes.inventory.domain.StockEntity;
import com.minimes.inventory.domain.StockFixture;
import com.minimes.inventory.dto.request.StockReceiptRequest;
import com.minimes.inventory.dto.response.StockResponse;
import com.minimes.inventory.policy.FefoPickPolicy;
import com.minimes.inventory.policy.FifoPickPolicy;
import com.minimes.inventory.policy.MaterialPickPolicies;
import com.minimes.inventory.repository.MaterialLotRepository;
import com.minimes.inventory.repository.StockHistoryRepository;
import com.minimes.inventory.repository.StockLedger;
import com.minimes.inventory.repository.StockRepository;
import com.minimes.master.domain.ItemEntity;
import com.minimes.master.domain.ItemFixture;
import com.minimes.master.repository.ItemRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 재고 서비스 단위 테스트, 리포지토리는 가짜 */
@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-01T05:30:00Z");

    @Mock
    private StockRepository stockRepository;

    @Mock
    private StockHistoryRepository stockHistoryRepository;

    @Mock
    private MaterialLotRepository materialLotRepository;

    @Mock
    private ItemRepository itemRepository;

    private StockService stockService;

    @BeforeEach
    void setUp() {
        stockService = new StockService(
                stockRepository,
                stockHistoryRepository,
                new StockLedger(
                        stockRepository,
                        stockHistoryRepository,
                        materialLotRepository,
                        new MaterialPickPolicies(List.of(new FifoPickPolicy(), new FefoPickPolicy()))),
                itemRepository,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void 자재를_입고하면_현재고를_늘리고_이력과_사용_기한이_적힌_원료_LOT_을_남긴다() {
        ItemEntity item = ItemFixture.resin();
        StockEntity stock = StockFixture.stock(1L, 500L);
        given(itemRepository.get(1L)).willReturn(item);
        given(materialLotRepository.nextNumber()).willReturn(7L);
        given(stockRepository.getByItemId(1L)).willReturn(stock);

        StockResponse response = stockService.receive(1L, new StockReceiptRequest(500L, LocalDate.of(2027, 6, 30)));

        verify(stockRepository).increaseOrThrow(1L, 500L, NOW);
        verify(stockHistoryRepository).save(any());
        ArgumentCaptor<MaterialLotEntity> saved = ArgumentCaptor.forClass(MaterialLotEntity.class);
        verify(materialLotRepository).save(saved.capture());
        assertThat(saved.getValue().getLotNumber()).isEqualTo("RM-20261201-007");
        assertThat(saved.getValue().getRemainingQuantity()).isEqualTo(500L);
        assertThat(saved.getValue().getExpiresOn()).isEqualTo(LocalDate.of(2027, 6, 30));
        assertThat(response).isEqualTo(StockResponse.of(stock, item));
    }

    @Test
    void 수량이_1_미만이면_재고를_바꾸지_않고_거부한다() {
        given(itemRepository.get(1L)).willReturn(ItemFixture.resin());

        assertThatThrownBy(() -> stockService.receive(1L, new StockReceiptRequest(0L, null)))
                .isInstanceOf(ClientErrorException.class)
                .hasFieldOrPropertyWithValue("errorCode", ClientErrorCode.INVALID_QUANTITY);

        verify(stockRepository, never()).increaseOrThrow(1L, 0L, NOW);
        verifyNoInteractions(stockHistoryRepository, materialLotRepository);
    }

    @Test
    void 완제품이면_재고를_바꾸지_않고_거부한다() {
        given(itemRepository.get(3L)).willReturn(ItemFixture.paintWhite());

        assertThatThrownBy(() -> stockService.receive(3L, new StockReceiptRequest(10L, null)))
                .isInstanceOf(ClientErrorException.class)
                .hasFieldOrPropertyWithValue("errorCode", ClientErrorCode.NOT_RECEIVABLE_ITEM);

        verify(stockRepository, never()).increaseOrThrow(3L, 10L, NOW);
        verifyNoInteractions(stockHistoryRepository, materialLotRepository);
    }

    @Test
    void 현재고_목록은_재고마다_같은_식별자의_품목을_붙인다() {
        ItemEntity resin = ItemFixture.resin();
        ItemEntity tio2 = ItemFixture.tio2();
        StockEntity resinStock = StockFixture.stock(1L, 0L);
        StockEntity tio2Stock = StockFixture.stock(2L, 0L);
        given(itemRepository.findAll()).willReturn(List.of(tio2, resin));
        given(stockRepository.findAllByOrderByItemIdAsc()).willReturn(List.of(resinStock, tio2Stock));

        List<StockResponse> responses = stockService.getStocks();

        assertThat(responses).containsExactly(StockResponse.of(resinStock, resin), StockResponse.of(tio2Stock, tio2));
    }
}
