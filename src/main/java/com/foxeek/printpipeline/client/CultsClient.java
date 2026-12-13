package com.foxeek.printpipeline.client;

import com.foxeek.printpipeline.dto.CreationDto;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CultsClient {

    private final HttpSyncGraphQlClient httpSyncGraphQlClient;
    private static final String MY_CREATIONS_QUERY = """
            query MyCreations {
            myself {
                creationsBatch(limit: 100) {
                  total
                  results {
                    identifier
                    name
                    slug
                    viewsCount
                    price {
                      cents
                      currency
                    }
                  }
                }
              }
              }
            """;

    public CultsClient(HttpSyncGraphQlClient httpSyncGraphQlClient) {
        this.httpSyncGraphQlClient = httpSyncGraphQlClient;
    }

    public List<CreationDto> fetchMyCreations(){
        return httpSyncGraphQlClient.document(MY_CREATIONS_QUERY)
                .retrieveSync("myself.creationsBatch.results")
                .toEntityList(CreationDto.class);
    }
}
