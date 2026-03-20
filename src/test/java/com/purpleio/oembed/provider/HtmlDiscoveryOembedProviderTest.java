package com.purpleio.oembed.provider;

import com.purpleio.oembed.provider.impl.HtmlDiscoveryOembedProvider;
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
class HtmlDiscoveryOembedProviderTest {

    @Mock
    private RestTemplate restTemplate;

    private HtmlDiscoveryOembedProvider provider;

    @BeforeEach
    void setUp() {
        provider = new HtmlDiscoveryOembedProvider(restTemplate);
    }

    @Test
    @DisplayName("supports()는 항상 true (fallback provider)")
    void supports_alwaysTrue() {
        assertThat(provider.supports("https://any-site.com/video")).isTrue();
        assertThat(provider.supports("https://example.com")).isTrue();
    }

    @Test
    @DisplayName("<link type=application/json+oembed> 태그가 있으면 href 반환")
    void buildOembedUrl_htmlWithOembedLink_returnsHref() {
        String url = "https://example.com/video";
        String html = "<html><head>" +
                "<link type=\"application/json+oembed\" href=\"https://example.com/oembed?url=video\" />" +
                "</head></html>";
        given(restTemplate.getForObject(url, String.class)).willReturn(html);

        String result = provider.buildOembedUrl(url);

        assertThat(result).isEqualTo("https://example.com/oembed?url=video");
    }

    @Test
    @DisplayName("단따옴표 href도 정상 파싱")
    void buildOembedUrl_singleQuoteHref_returnsHref() {
        String url = "https://example.com/video";
        String html = "<link type='application/json+oembed' href='https://example.com/oembed?url=video' />";
        given(restTemplate.getForObject(url, String.class)).willReturn(html);

        assertThat(provider.buildOembedUrl(url))
                .isEqualTo("https://example.com/oembed?url=video");
    }

    @Test
    @DisplayName("oEmbed <link> 태그가 없으면 IllegalStateException")
    void buildOembedUrl_htmlWithoutOembedLink_throwsIllegalState() {
        String url = "https://example.com/no-oembed";
        given(restTemplate.getForObject(url, String.class))
                .willReturn("<html><body>no oembed link here</body></html>");

        assertThatThrownBy(() -> provider.buildOembedUrl(url))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("HTML fetch 실패 시 IllegalStateException")
    void buildOembedUrl_fetchFails_throwsIllegalState() {
        String url = "https://example.com/video";
        given(restTemplate.getForObject(url, String.class))
                .willThrow(new RuntimeException("Connection refused"));

        assertThatThrownBy(() -> provider.buildOembedUrl(url))
                .isInstanceOf(IllegalStateException.class);
    }
}
