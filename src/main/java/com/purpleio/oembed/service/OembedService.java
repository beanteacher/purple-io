package com.purpleio.oembed.service;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.provider.OembedProviderFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class OembedService {

    private final RestTemplate restTemplate;
    private final OembedProviderFactory providerFactory;

    public OembedDto.RawResponse search(String url) {
        String oembedApiUrl = providerFactory.getProvider(url).buildOembedUrl(url);
        return restTemplate.getForObject(oembedApiUrl, OembedDto.RawResponse.class);
    }
}
