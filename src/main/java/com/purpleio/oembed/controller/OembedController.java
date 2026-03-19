package com.purpleio.oembed.controller;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.service.OembedService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OembedController {

    private final OembedService oembedService;

    public OembedController(OembedService oembedService) {
        this.oembedService = oembedService;
    }

    /**
     * GET /api/oembed?url={url}
     * 입력 URL의 oEmbed 데이터를 반환합니다.
     */
    @GetMapping("/oembed")
    public ResponseEntity<OembedDto.Response> getOembed(@RequestParam String url) {
        OembedDto.Response response = oembedService.fetch(url);
        return ResponseEntity.ok(response);
    }
}
