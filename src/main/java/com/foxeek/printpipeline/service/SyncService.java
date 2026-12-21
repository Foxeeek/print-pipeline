package com.foxeek.printpipeline.service;

import com.foxeek.printpipeline.client.CultsClient;
import com.foxeek.printpipeline.dto.SaleDto;
import com.foxeek.printpipeline.entity.CreationDetails;
import com.foxeek.printpipeline.dto.CreationDto;
import com.foxeek.printpipeline.dto.SyncResult;
import com.foxeek.printpipeline.entity.Creation;
import com.foxeek.printpipeline.entity.Sale;
import com.foxeek.printpipeline.entity.SaleDetails;
import com.foxeek.printpipeline.repository.CreationRepository;
import com.foxeek.printpipeline.repository.SaleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SyncService {
    private final CultsClient client;
    private final CreationRepository creationRepository;
    private final SaleRepository saleRepository;
    private static final Logger log = LoggerFactory.getLogger(SyncService.class);


    public SyncService(CultsClient client, CreationRepository creationRepository, SaleRepository saleRepository) {
        this.client = client;
        this.creationRepository = creationRepository;
        this.saleRepository = saleRepository;
    }

    public SyncResult syncSales(){
        List<String> ids = saleRepository.findAllCultsSaleIds();
        Set<String> knownIds = new HashSet<>(ids);

        int createdSales = 0;
        int skippedSales = 0;

        for (SaleDto sale : client.fetchMySales()){


            if (knownIds.add(sale.id())){
                String cultsCreationId = sale.creation() == null ? null : sale.creation().identifier();

                SaleDetails saleDetails = new SaleDetails(
                        sale.createdAt().toInstant(),
                        cultsCreationId,
                        sale.income().cents(),
                        sale.totalTaxed().cents(),
                        sale.income().currency()
                );

                Sale newSale = new Sale(sale.id(), saleDetails);
                createdSales++;
                saleRepository.save(newSale);
            }else {
                skippedSales++;
            }
        }
        log.info("Sales synced: {} new, {} skipped", createdSales ,skippedSales);
        return new SyncResult(createdSales,skippedSales);
    }

    public SyncResult syncCreations(){
        int createdCreations = 0;
        int updatedCreations = 0;

        for (CreationDto creation :client.fetchMyCreations()){
            boolean created = syncCreation(creation);
            if (created){
                createdCreations++;
            } else {
                updatedCreations++;
            }
        }

        log.info("Creations synced: {} new, {} updated", createdCreations ,updatedCreations);
    return new SyncResult(createdCreations,updatedCreations);
    }

    private boolean syncCreation(CreationDto creation) {
        CreationDetails details = new CreationDetails(
                creation.name(),
                creation.slug(),
                creation.viewsCount(),
                creation.price().cents(),
                creation.price().currency()
        );
        Creation entity = creationRepository.findByCultsId(creation.identifier())
                .orElseGet(() -> new Creation(creation.identifier(),details));

        boolean isNew = entity.getId() == null;

        entity.updateFrom(details);

        creationRepository.save(entity);

        return isNew;
    }

}

