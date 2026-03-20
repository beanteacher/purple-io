package com.purpleio.oembed.provider.impl;

import com.purpleio.oembed.provider.AbstractOembedProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HTML oEmbed Discovery Provider (Fallback).
 * providers.json에서 매칭되지 않은 URL에 대해
 * 해당 페이지의 HTML에서 아래 태그를 파싱하여 oEmbed URL을 추출합니다.
 *
 * <link rel="alternate" type="application/json+oembed" href="...">
 *
 * oEmbed 스펙 §7: https://oembed.com/#section7
 */
@Slf4j
@Component
@Order(3)
@RequiredArgsConstructor
public class HtmlDiscoveryOembedProvider extends AbstractOembedProvider {

    private static final Pattern OEMBED_LINK_PATTERN = Pattern.compile(
            "<link[^>]+type=[\"']application/json\\+oembed[\"'][^>]+href=[\"']([^\"']+)[\"']",
            Pattern.CASE_INSENSITIVE
    );

    private final RestTemplate restTemplate;

    @Override
    protected Optional<String> resolveOembedUrl(String url) {
        try {
            String html = restTemplate.getForObject(url, String.class);
            if (html == null) return Optional.empty();
            Matcher matcher = OEMBED_LINK_PATTERN.matcher(html);
            if (matcher.find()) {
                return Optional.of(matcher.group(1));
            }
        } catch (Exception e) {
            log.debug("HTML Discovery 실패 [{}]: {}", url, e.getMessage());
        }
        return Optional.empty();
    }
}
