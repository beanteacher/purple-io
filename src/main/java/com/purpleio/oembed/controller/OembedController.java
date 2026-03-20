package com.purpleio.oembed.controller;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.service.OembedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/oembed")
@RequiredArgsConstructor
public class OembedController {

    private final OembedService oembedService;

    @GetMapping
    public ResponseEntity<OembedDto.RawResponse> search(@RequestParam String url) {
        return ResponseEntity.ok(oembedService.search(url));
    }
}
