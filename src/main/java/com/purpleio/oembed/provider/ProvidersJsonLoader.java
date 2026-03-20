package com.purpleio.oembed.provider;

import com.purpleio.oembed.dto.ProvidersJsonDto;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProvidersJsonLoader {

    private static final String PROVIDERS_URL = "https://oembed.com/providers.json";

    private final RestTemplate restTemplate;
    private List<ProvidersJsonDto.Provider> providers = Collections.emptyList();

    /*
    * 애플리케이션 시작 시 oembed.com/providers.json을 로드하여 메모리에 캐싱합니다. (oembed를 지원하는 provider 모음)
    * */
    @PostConstruct
    public void load() {
        try {
            ProvidersJsonDto.Provider[] entries = restTemplate.getForObject(PROVIDERS_URL, ProvidersJsonDto.Provider[].class);
            if (entries != null) {
                providers = Arrays.asList(entries);
                log.info("oEmbed providers.json 로드 완료: {}개 제공자", providers.size());
            }
        } catch (Exception e) {
            log.warn("providers.json 로드 실패 — HTML Discovery만 사용됩니다: {}", e.getMessage());
        }
    }

    public boolean isSupported(String url) {
        return providers.stream()
                .flatMap(provider -> provider.endpoints().stream())
                .anyMatch(endpoint -> endpoint.schemes() != null &&
                        endpoint.schemes().stream()
                                .anyMatch(scheme -> matchesProviderScheme(url, scheme))
                );
    }

    public Optional<String> findEndpointUrl(String url) {
        return providers.stream()
                .flatMap(provider -> provider.endpoints().stream())
                .filter(endpoint -> endpoint.schemes() != null &&
                        endpoint.schemes().stream()
                                .anyMatch(scheme -> matchesProviderScheme(url, scheme))
                )
                .map(ProvidersJsonDto.Endpoint::url)
                .findFirst();
    }

    /**
     * providers.json의 scheme 패턴('*' 와일드카드)을 정규식으로 변환하여 URL을 매칭합니다.
     * 예: "https://*.youtube.com/watch*" → "https://.*\\.youtube\\.com/watch.*"
     */
    private boolean matchesProviderScheme(String url, String scheme) {
        String regex = Arrays.stream(scheme.split("\\*", -1))
                .map(Pattern::quote)
                .collect(Collectors.joining(".*"));
        return url.matches(regex);
    }
}
