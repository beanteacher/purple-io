package com.purpleio.oembed.provider;

import java.util.Optional;

/**
 * Template Method Pattern
 * buildOembedUrl의 흐름(resolveOembedUrl 호출 → 검증)을 정의하고,
 * oEmbed URL을 실제로 해석하는 방법은 서브클래스에 위임합니다.
 */
public abstract class AbstractOembedProvider implements OembedProvider {

    @Override
    public final String buildOembedUrl(String url) {
        return resolveOembedUrl(url)
                .orElseThrow(() -> new IllegalStateException("oEmbed URL을 찾을 수 없습니다: " + url));
    }

    /**
     * 플랫폼별 oEmbed 호출 URL을 해석합니다.
     * 해석에 실패한 경우 Optional.empty()를 반환합니다.
     */
    protected abstract Optional<String> resolveOembedUrl(String url);
}
