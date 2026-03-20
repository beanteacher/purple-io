package com.purpleio.oembed.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

public class OembedDto {

    /**
     * oEmbed API 원시 응답 (JSON 역직렬화 및 클라이언트 응답 겸용)
     * 각 제공자마다 필드가 다를 수 있으므로 unknown 필드 무시
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RawResponse(
            String type,
            String title,
            @JsonProperty("author_name") String authorName,
            @JsonProperty("author_url") String authorUrl,
            @JsonProperty("provider_name") String providerName,
            @JsonProperty("provider_url") String providerUrl,
            @JsonProperty("thumbnail_url") String thumbnailUrl,
            @JsonProperty("thumbnail_width") Integer thumbnailWidth,
            @JsonProperty("thumbnail_height") Integer thumbnailHeight,
            String html,
            Integer width,
            Integer height,
            String url,
            String version
    ) {}
}
