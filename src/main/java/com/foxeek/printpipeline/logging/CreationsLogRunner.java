package com.foxeek.printpipeline.logging;

import com.foxeek.printpipeline.client.CultsClient;
import com.foxeek.printpipeline.dto.CreationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CreationsLogRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CreationsLogRunner.class);
    private final CultsClient client;


    public CreationsLogRunner(CultsClient client) {
        this.client = client;
    }

    @Override
    public void run(String... args) throws Exception {

        List<CreationDto> creationDtos = client.fetchMyCreations();
        log.info("Found {} creations",creationDtos.size());

        for (CreationDto creationDto : creationDtos){
            log.info("- {}", creationDto.name());
        }

    }
}
