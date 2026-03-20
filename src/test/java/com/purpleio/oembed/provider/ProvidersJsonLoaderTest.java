package com.purpleio.oembed.provider;

import com.purpleio.oembed.dto.ProvidersJsonDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ProvidersJsonLoaderTest {

    @Mock
    private RestTemplate restTemplate;

    private ProvidersJsonLoader loader;

    @BeforeEach
    void setUp() {
        loader = new ProvidersJsonLoader(restTemplate);
    }

    private ProvidersJsonDto.Provider[] testProviders() {
        ProvidersJsonDto.Endpoint endpoint = new ProvidersJsonDto.Endpoint(
                List.of("https://*.youtube.com/watch*", "https://youtu.be/*"),
                "https://www.youtube.com/oembed"
        );
        return new ProvidersJsonDto.Provider[]{
                new ProvidersJsonDto.Provider("YouTube", "https://www.youtube.com/", List.of(endpoint))
        };
    }

    @Test
    @DisplayName("providers.json 로드 후 YouTube URL 매칭 성공")
    void isSupported_youtubeUrl_returnsTrue() {
        given(restTemplate.getForObject(anyString(), eq(ProvidersJsonDto.Provider[].class)))
                .willReturn(testProviders());
        loader.load();

        assertThat(loader.isSupported("https://www.youtube.com/watch?v=test")).isTrue();
        assertThat(loader.isSupported("https://youtu.be/test")).isTrue();
    }

    @Test
    @DisplayName("providers.json에 없는 URL은 isSupported() = false")
    void isSupported_unknownUrl_returnsFalse() {
        given(restTemplate.getForObject(anyString(), eq(ProvidersJsonDto.Provider[].class)))
                .willReturn(testProviders());
        loader.load();

        assertThat(loader.isSupported("https://vimeo.com/123")).isFalse();
        assertThat(loader.isSupported("https://unknown-site.com/video")).isFalse();
    }

    @Test
    @DisplayName("매칭된 URL의 oEmbed 엔드포인트 반환")
    void findEndpointUrl_youtubeUrl_returnsEndpoint() {
        given(restTemplate.getForObject(anyString(), eq(ProvidersJsonDto.Provider[].class)))
                .willReturn(testProviders());
        loader.load();

        Optional<String> result = loader.findEndpointUrl("https://www.youtube.com/watch?v=test");

        assertThat(result).isPresent().contains("https://www.youtube.com/oembed");
    }

    @Test
    @DisplayName("매칭 실패 시 Optional.empty() 반환")
    void findEndpointUrl_unknownUrl_returnsEmpty() {
        given(restTemplate.getForObject(anyString(), eq(ProvidersJsonDto.Provider[].class)))
                .willReturn(testProviders());
        loader.load();

        assertThat(loader.findEndpointUrl("https://unknown-site.com/video")).isEmpty();
    }

    @Test
    @DisplayName("providers.json 로드 실패 시 모든 URL이 미지원 처리")
    void load_fails_allUrlsUnsupported() {
        given(restTemplate.getForObject(anyString(), eq(ProvidersJsonDto.Provider[].class)))
                .willThrow(new RuntimeException("Network error"));
        loader.load();

        assertThat(loader.isSupported("https://www.youtube.com/watch?v=test")).isFalse();
    }
}
