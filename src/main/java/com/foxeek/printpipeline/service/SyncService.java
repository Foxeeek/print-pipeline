package com.foxeek.printpipeline.service;

import com.foxeek.printpipeline.client.CultsClient;
import com.foxeek.printpipeline.entity.CreationDetails;
import com.foxeek.printpipeline.dto.CreationDto;
import com.foxeek.printpipeline.dto.SyncResult;
import com.foxeek.printpipeline.entity.Creation;
import com.foxeek.printpipeline.repository.CreationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SyncService {
    private final CultsClient client;
    private final CreationRepository creationRepository;
    private static final Logger log = LoggerFactory.getLogger(SyncService.class);


    public SyncService(CultsClient client, CreationRepository creationRepository) {
        this.client = client;
        this.creationRepository = creationRepository;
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

