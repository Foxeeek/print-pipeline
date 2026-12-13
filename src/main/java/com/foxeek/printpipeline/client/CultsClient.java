package com.foxeek.printpipeline.client;

import com.foxeek.printpipeline.dto.CreationDto;
import com.foxeek.printpipeline.dto.SaleDto;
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
    private static final String MY_SALES_QUERY = """
            query MySales {
                 myself {
                   salesBatch(limit: 100) {
                     total
                     results {
                       id
                       createdAt
                       creation {
                         identifier
                       }
                       income {
                         cents
                         currency
                       }
                       totalTaxed {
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
    
    public List<SaleDto> fetchMySales(){
        return httpSyncGraphQlClient.document(MY_SALES_QUERY)
                .retrieveSync("myself.salesBatch.results")
                .toEntityList(SaleDto.class);
    }


}
