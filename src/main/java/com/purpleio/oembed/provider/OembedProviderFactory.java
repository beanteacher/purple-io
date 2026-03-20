package com.purpleio.oembed.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OembedProviderFactory {

    private final List<OembedProvider> providers;

    public OembedProvider getProvider(String url) {
        return providers.stream()
                .filter(p -> p.supports(url))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("지원하지 않는 URL입니다: " + url));
    }
}
