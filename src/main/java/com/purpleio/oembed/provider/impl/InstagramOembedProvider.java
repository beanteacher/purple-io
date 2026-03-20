package com.purpleio.oembed.provider.impl;

import com.purpleio.oembed.provider.OembedProvider;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Instagram oEmbed 명시적 거부 Provider.
 * providers.json에 Instagram이 등록되어 있으나 실제 API는 access_token 없이 동작하지 않으므로,
 * ProvidersJsonOembedProvider보다 먼저(@Order(1)) 차단하여 의미 있는 오류를 반환합니다.
 *
 * Meta(Instagram)는 2020년 10월 이후 oEmbed API를 비공개화하여
 * Facebook 개발자 앱 승인(access_token) 없이는 사용이 불가합니다.
 */
@Component
@Order(1)
public class InstagramOembedProvider implements OembedProvider {

    @Override
    public boolean supports(String url) {
        return url.contains("instagram.com");
    }

    @Override
    public String buildOembedUrl(String url) {
        throw new UnsupportedOperationException(
                "Instagram oEmbed는 지원되지 않습니다. " +
                "Meta(Instagram)는 2020년 10월 이후 oEmbed API를 비공개화하여 " +
                "Facebook 개발자 앱 승인(access_token) 없이는 사용이 불가합니다."
        );
    }
}
