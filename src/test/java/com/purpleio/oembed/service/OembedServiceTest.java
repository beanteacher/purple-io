package com.purpleio.oembed.service;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.provider.OembedProvider;
import com.purpleio.oembed.provider.OembedProviderFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class OembedServiceTest {

    @Mock private RestTemplate restTemplate;
    @Mock private OembedProviderFactory providerFactory;
    @Mock private OembedProvider provider;

    private OembedService service;

    @BeforeEach
    void setUp() {
        service = new OembedService(restTemplate, providerFactory);
    }

    private OembedDto.RawResponse mockRaw(String providerName) {
        return new OembedDto.RawResponse(
                "video", "테스트 제목", "작성자", "https://author.url",
                providerName, "https://provider.url",
                "https://example.com/thumb.jpg", 480, 360,
                "<iframe src='...'></iframe>", 560, 315,
                null, "1.0"
        );
    }

    @Test
    @DisplayName("Factory가 반환한 Provider의 URL로 oEmbed API 호출 → RawResponse 반환")
    void search_success() {
        String url = "https://www.youtube.com/watch?v=test";
        String oembedApiUrl = "https://www.youtube.com/oembed?url=...";

        given(providerFactory.getProvider(url)).willReturn(provider);
        given(provider.buildOembedUrl(url)).willReturn(oembedApiUrl);
        given(restTemplate.getForObject(oembedApiUrl, OembedDto.RawResponse.class))
                .willReturn(mockRaw("YouTube"));

        OembedDto.RawResponse result = service.search(url);

        assertThat(result.providerName()).isEqualTo("YouTube");
        assertThat(result.title()).isEqualTo("테스트 제목");
        assertThat(result.thumbnailUrl()).isEqualTo("https://example.com/thumb.jpg");
    }

    @Test
    @DisplayName("지원하지 않는 URL → Factory의 IllegalArgumentException 전파")
    void search_unsupportedUrl_throwsIllegalArgument() {
        String url = "https://example.com/video";
        given(providerFactory.getProvider(url))
                .willThrow(new IllegalArgumentException("지원하지 않는 URL입니다: " + url));

        assertThatThrownBy(() -> service.search(url))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("지원하지 않는 URL");
    }

    @Test
    @DisplayName("Instagram URL → Provider의 UnsupportedOperationException 전파")
    void search_instagram_throwsUnsupported() {
        String url = "https://www.instagram.com/p/test/";
        given(providerFactory.getProvider(url)).willReturn(provider);
        given(provider.buildOembedUrl(url))
                .willThrow(new UnsupportedOperationException("Instagram oEmbed는 지원되지 않습니다."));

        assertThatThrownBy(() -> service.search(url))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Instagram");
    }
}
