package com.foxeek.printpipeline.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.web.client.RestClient;

/**
 * Creates the GraphQL client for the Cults API as a Spring bean (D12).
 * Any class can get it through its constructor, e.g. CultsClient(HttpSyncGraphQlClient graphQlClient).
 */
@Configuration
@EnableConfigurationProperties(CultsProperties.class)
public class CultsClientConfig {

    /**
     * restClientBuilder comes from Spring Boot (starter-restclient). It is already set up
     * with Boot's Jackson, so JSON -> records works the same way as in the rest of the app.
     */
    @Bean
    HttpSyncGraphQlClient cultsGraphQlClient(RestClient.Builder restClientBuilder, CultsProperties cults) {
        return HttpSyncGraphQlClient.builder(restClientBuilder.build())
                .url(cults.graphqlUrl())
                // HTTP Basic: "Authorization: Basic base64(username:apiKey)" on every request.
                .headers(headers -> headers.setBasicAuth(cults.username(), cults.apiKey()))
                .build();
    }
}
