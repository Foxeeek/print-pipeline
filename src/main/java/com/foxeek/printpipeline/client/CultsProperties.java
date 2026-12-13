package com.foxeek.printpipeline.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cults API settings from application.yml (section "cults:").
 * Spring fills this record at start: graphql-url -> graphqlUrl, api-key -> apiKey.
 * The real values come from .env (see application.yml), never from a committed file.
 */
@ConfigurationProperties(prefix = "cults")
public record CultsProperties(String graphqlUrl, String username, String apiKey) {

    /**
     * A record's default toString() prints every component, the API key too.
     * We override it, so a log line or an error message can never show the key.
     */
    @Override
    public String toString() {
        return "CultsProperties[graphqlUrl=" + graphqlUrl + ", username=" + username + ", apiKey=***]";
    }
}
