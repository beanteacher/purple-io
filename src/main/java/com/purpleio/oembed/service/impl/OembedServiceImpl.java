package com.purpleio.oembed.service.impl;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.service.OembedService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OembedServiceImpl implements OembedService {

    private final RestTemplate restTemplate;

    public OembedServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public OembedDto.Response fetch(String url) {
        String oembedApiUrl = resolveOembedUrl(url);
        OembedDto.RawResponse raw = restTemplate.getForObject(oembedApiUrl, OembedDto.RawResponse.class);
        if (raw == null) {
            throw new IllegalStateException("oEmbed 응답이 비어있습니다.");
        }
        return OembedDto.Response.from(raw, url);
    }

    /**
     * 입력 URL을 보고 해당 제공자의 oEmbed API URL을 반환합니다.
     *
     * Instagram 지원 불가 사유:
     *   Meta(Instagram)는 2020년 10월 이후 oEmbed API를 비공개화하여
     *   Facebook 개발자 앱 승인(access_token)이 없는 경우 사용이 불가합니다.
     *   일반 공개 엔드포인트(api.instagram.com/oembed)는 더 이상 작동하지 않습니다.
     */
    private String resolveOembedUrl(String url) {
        if (url.contains("youtube.com") || url.contains("youtu.be")) {
            return UriComponentsBuilder
                    .fromHttpUrl("https://www.youtube.com/oembed")
                    .queryParam("url", url)
                    .queryParam("format", "json")
                    .build().toUriString();
        }
        if (url.contains("vimeo.com")) {
            return UriComponentsBuilder
                    .fromHttpUrl("https://vimeo.com/api/oembed.json")
                    .queryParam("url", url)
                    .build().toUriString();
        }
        if (url.contains("twitter.com") || url.contains("x.com")) {
            return UriComponentsBuilder
                    .fromHttpUrl("https://publish.twitter.com/oembed")
                    .queryParam("url", url)
                    .build().toUriString();
        }
        if (url.contains("instagram.com")) {
            throw new UnsupportedOperationException(
                    "Instagram oEmbed는 지원되지 않습니다. " +
                    "Meta(Instagram)는 2020년 10월 이후 oEmbed API를 비공개화하여 " +
                    "Facebook 개발자 앱 승인(access_token) 없이는 사용이 불가합니다."
            );
        }
        throw new IllegalArgumentException("지원하지 않는 URL입니다: " + url);
    }
}
