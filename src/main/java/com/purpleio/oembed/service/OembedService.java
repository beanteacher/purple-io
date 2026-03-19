package com.purpleio.oembed.service;

import com.purpleio.oembed.dto.OembedDto;

public interface OembedService {
    OembedDto.Response fetch(String url);
}
