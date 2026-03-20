package com.purpleio.oembed.provider;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

class OembedProviderFactoryTest {

    @Test
    @DisplayName("supports()가 true인 첫 번째 Provider를 반환한다")
    void getProvider_returnsFirstSupportingProvider() {
        OembedProvider p1 = mock(OembedProvider.class);
        OembedProvider p2 = mock(OembedProvider.class);
        given(p1.supports(anyString())).willReturn(false);
        given(p2.supports(anyString())).willReturn(true);

        OembedProviderFactory factory = new OembedProviderFactory(List.of(p1, p2));

        assertThat(factory.getProvider("https://example.com")).isSameAs(p2);
    }

    @Test
    @DisplayName("supports()가 true인 Provider가 없으면 IllegalArgumentException")
    void getProvider_noMatch_throwsIllegalArgument() {
        OembedProvider p1 = mock(OembedProvider.class);
        given(p1.supports(anyString())).willReturn(false);

        OembedProviderFactory factory = new OembedProviderFactory(List.of(p1));

        assertThatThrownBy(() -> factory.getProvider("https://example.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("지원하지 않는 URL");
    }

    @Test
    @DisplayName("Provider 리스트가 비어있으면 IllegalArgumentException")
    void getProvider_emptyProviders_throwsIllegalArgument() {
        OembedProviderFactory factory = new OembedProviderFactory(List.of());

        assertThatThrownBy(() -> factory.getProvider("https://example.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
