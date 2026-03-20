package com.purpleio.oembed.provider;

public interface OembedProvider {

    /**
     * 기본적으로 모든 URL을 지원합니다.
     * 특정 플랫폼만 처리해야 하는 Provider는 이 메서드를 오버라이드합니다.
     */
    default boolean supports(String url) {
        return true;
    }

    String buildOembedUrl(String url);
}
