package com.purpleio.oembed.provider;

import com.purpleio.oembed.provider.impl.InstagramOembedProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class InstagramOembedProviderTest {

    private InstagramOembedProvider provider;

    @BeforeEach
    void setUp() {
        provider = new InstagramOembedProvider();
    }

    @Test
    @DisplayName("instagram.com URL은 supports() = true")
    void supports_instagramUrl_returnsTrue() {
        assertThat(provider.supports("https://www.instagram.com/p/BUawPlPF_Rx/")).isTrue();
        assertThat(provider.supports("https://instagram.com/p/test/")).isTrue();
    }

    @Test
    @DisplayName("instagram.com 외 URL은 supports() = false")
    void supports_otherUrl_returnsFalse() {
        assertThat(provider.supports("https://www.youtube.com/watch?v=test")).isFalse();
        assertThat(provider.supports("https://vimeo.com/123")).isFalse();
    }

    @Test
    @DisplayName("buildOembedUrl() 호출 시 UnsupportedOperationException")
    void buildOembedUrl_throwsUnsupportedOperation() {
        assertThatThrownBy(() -> provider.buildOembedUrl("https://www.instagram.com/p/test/"))
                .isInstanceOf(UnsupportedOperationException.class)
                .hasMessageContaining("Instagram");
    }
}
