package com.purpleio.oembed.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class ProvidersJsonDto {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Provider(
            @JsonProperty("provider_name") String providerName,
            @JsonProperty("provider_url") String providerUrl,
            List<Endpoint> endpoints
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Endpoint(
            List<String> schemes,
            String url
    ) {}
}
