package com.purpleio.oembed.provider.impl;

import com.purpleio.oembed.provider.AbstractOembedProvider;
import com.purpleio.oembed.provider.ProvidersJsonLoader;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Optional;

/**
 * oembed.com/providers.json 기반 동적 Provider.
 * 앱 시작 시 로드된 수백 개의 플랫폼 scheme 패턴과 URL을 매칭합니다.
 */
@Component
@Order(2)
@RequiredArgsConstructor
public class ProvidersJsonOembedProvider extends AbstractOembedProvider {

    private final ProvidersJsonLoader loader;

    @Override
    public boolean supports(String url) {
        return loader.isSupported(url);
    }

    @Override
    protected Optional<String> resolveOembedUrl(String url) {
        return loader.findEndpointUrl(url)
                .map(endpoint -> endpoint.replace("{format}", "json"))
                .map(endpoint -> UriComponentsBuilder.fromHttpUrl(endpoint)
                        .queryParam("url", url)
                        .build().toUriString());
    }
}
