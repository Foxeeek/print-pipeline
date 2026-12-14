package com.foxeek.printpipeline.client;

import com.foxeek.printpipeline.dto.CreationDto;
import com.foxeek.printpipeline.dto.SaleDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.graphql.client.ClientGraphQlResponse;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CultsClient {

    private static final int PAGE_SIZE = 100;

    private static final Logger log = LoggerFactory.getLogger(CultsClient.class);

    private final HttpSyncGraphQlClient httpSyncGraphQlClient;
    private static final String MY_CREATIONS_QUERY = """
            query MyCreations($limit: Int, $offset: Int) {
            myself {
                creationsBatch(limit: $limit, offset: $offset) {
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
            query MySales($limit: Int, $offset: Int) {
                 myself {
                   salesBatch(limit: $limit, offset: $offset) {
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
        int offset = 0;
        int total = 0;

        List<CreationDto> allCreations = new ArrayList<>();
        List<CreationDto> page = new ArrayList<>();

        do {
            ClientGraphQlResponse response = httpSyncGraphQlClient.document(MY_CREATIONS_QUERY)
                    .variable("limit", PAGE_SIZE)
                    .variable("offset",offset)
                    .executeSync();
            total = response.field("myself.creationsBatch.total").toEntity(Integer.class);
            page = response.field("myself.creationsBatch.results").toEntityList(CreationDto.class);

            log.info("Offset {}; Pages {} ; Total {}", offset,page.size(),total);

            if (page.isEmpty()){
                break;
            }

            addCreationPage(allCreations,page);

            offset += PAGE_SIZE;
        } while (offset < total);
            return allCreations;
    }
    
    public List<SaleDto> fetchMySales(){
        int offset = 0;

        int total = 0;

        List<SaleDto> allSales = new ArrayList<>();
        List<SaleDto> page = new ArrayList<>();

        do {
            ClientGraphQlResponse response = httpSyncGraphQlClient.document(MY_SALES_QUERY)
                    .variable("limit", PAGE_SIZE)
                    .variable("offset", offset)
                    .executeSync();

            total = response.field("myself.salesBatch.total").toEntity(Integer.class);
            page = response.field("myself.salesBatch.results").toEntityList(SaleDto.class);

            log.info("Offset {}; Pages {} ; Total {}", offset,page.size(),total);
            if (page.isEmpty()){
                break;
            }
            addSalePage(allSales,page);
            offset += PAGE_SIZE;
        } while (offset < total);
            return allSales;
    }
    private void addSalePage(List<SaleDto> all, List<SaleDto> page) {
        all.addAll(page);
    }
    private void addCreationPage(List<CreationDto> all, List<CreationDto> page) {
        all.addAll(page);
    }

}
