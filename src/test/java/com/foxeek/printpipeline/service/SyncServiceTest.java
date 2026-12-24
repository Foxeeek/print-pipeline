package com.foxeek.printpipeline.service;


import com.foxeek.printpipeline.client.CultsClient;
import com.foxeek.printpipeline.dto.CreationDto;
import com.foxeek.printpipeline.dto.MoneyDto;
import com.foxeek.printpipeline.dto.SaleDto;
import com.foxeek.printpipeline.entity.Creation;
import com.foxeek.printpipeline.entity.CreationDetails;
import com.foxeek.printpipeline.entity.Sale;
import com.foxeek.printpipeline.repository.CreationRepository;
import com.foxeek.printpipeline.repository.SaleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class SyncServiceTest {


    @Mock
    CreationRepository creationRepository;

    @Mock
    SaleRepository saleRepository;

    @Mock
    CultsClient client;

    @InjectMocks
    SyncService service;

    private Creation createCreation(String id){
        CreationDetails details = new CreationDetails(
                "Test",
                "Test",
                123,
                123,
                "EUR");
        return new Creation(id, details);
    }

    private SaleDto createSaleDto(String id){
        return new SaleDto(id, OffsetDateTime.parse("2026-12-01T10:00:00+01:00"),null,new MoneyDto(250,"EUR"),new MoneyDto(500,"EUR"));
    }


    @Test
    void newCreationIsSaved() {
        // given
        CreationDto dto = new CreationDto("c1", "Dragon", "dragon-slug", 100, new MoneyDto(250, "EUR"));
        when(client.fetchMyCreations()).thenReturn(List.of(dto));

        when(creationRepository.findByCultsId("c1")).thenReturn(Optional.empty());

        service.syncCreations();

        // then
        ArgumentCaptor<Creation> captor = ArgumentCaptor.forClass(Creation.class);
        verify(creationRepository).save(captor.capture());
        Creation saved = captor.getValue();

        assertEquals("c1",saved.getCultsId());
        assertEquals("Dragon",saved.getName());
        assertEquals("dragon-slug",saved.getSlug());
        assertEquals(100,saved.getViewsCount());
        assertEquals(250,saved.getPriceCents());
    }

    @Test
    void existingCreationIsUpdated(){
        Creation existing = createCreation("c1");

        CreationDto dto = new CreationDto("c1", "Dragon", "dragon-slug", 100, new MoneyDto(250, "EUR"));

        when(creationRepository.findByCultsId("c1")).thenReturn(Optional.of(existing));

        when(client.fetchMyCreations()).thenReturn(List.of(dto));

        service.syncCreations();

        // then
        ArgumentCaptor<Creation> captor = ArgumentCaptor.forClass(Creation.class);
        verify(creationRepository).save(captor.capture());
        Creation saved = captor.getValue();

        assertSame(existing,saved);
        assertEquals("Dragon",saved.getName());
        assertEquals("dragon-slug",saved.getSlug());
        assertEquals(100,saved.getViewsCount());
        assertEquals(250,saved.getPriceCents());
    }

    @Test
    void knownSaleIsSkipped(){

        when(client.fetchMySales()).thenReturn(List.of(createSaleDto("s1")));
        when(saleRepository.findAllCultsSaleIds()).thenReturn(List.of("s1"));

        service.syncSales();

        verify(saleRepository,never()).save(any());
    }

    @Test
    void newSaleIsSaved(){
        SaleDto sale = createSaleDto("s1");

        when(client.fetchMySales()).thenReturn(List.of(sale));
        when(saleRepository.findAllCultsSaleIds()).thenReturn(List.of());

        service.syncSales();

        ArgumentCaptor<Sale> captor = ArgumentCaptor.forClass(Sale.class);
        verify(saleRepository).save(captor.capture());

        Sale saved = captor.getValue();

        assertEquals("s1",saved.getCultsSaleId());
        assertEquals(250,saved.getIncomeCents());
        assertEquals(500,saved.getTotalTaxedCents());
        assertEquals("EUR",saved.getCurrency());
        assertNull(saved.getCultsCreationId());
        assertEquals(Instant.parse("2026-12-01T09:00:00Z"), saved.getCreatedAt());
    }
}
