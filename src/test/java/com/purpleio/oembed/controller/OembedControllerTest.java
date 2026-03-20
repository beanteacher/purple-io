package com.purpleio.oembed.controller;

import com.purpleio.oembed.dto.OembedDto;
import com.purpleio.oembed.service.OembedService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OembedController.class)
class OembedControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OembedService oembedService;

    private OembedDto.RawResponse mockRaw() {
        return new OembedDto.RawResponse(
                "video", "테스트 제목", "테스트 작성자", "https://author.url",
                "YouTube", "https://www.youtube.com/",
                "https://i.ytimg.com/vi/test/hqdefault.jpg", 480, 360,
                "<iframe src='https://www.youtube.com/embed/test'></iframe>",
                560, 315, null, "1.0"
        );
    }

    @Test
    @DisplayName("GET /api/oembed?url=... → 200 OK with JSON")
    void getOembed_success() throws Exception {
        String url = "https://www.youtube.com/watch?v=test";
        given(oembedService.search(url)).willReturn(mockRaw());

        mockMvc.perform(get("/api/oembed").param("url", url))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.provider_name").value("YouTube"))
                .andExpect(jsonPath("$.title").value("테스트 제목"))
                .andExpect(jsonPath("$.author_name").value("테스트 작성자"))
                .andExpect(jsonPath("$.thumbnail_url").value("https://i.ytimg.com/vi/test/hqdefault.jpg"));
    }

    @Test
    @DisplayName("url 파라미터 누락 → 400 Bad Request")
    void getOembed_missingParam() throws Exception {
        mockMvc.perform(get("/api/oembed"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("지원하지 않는 URL → 400 Bad Request with error message")
    void getOembed_illegalArgument() throws Exception {
        String url = "https://example.com/video";
        willThrow(new IllegalArgumentException("지원하지 않는 URL입니다: " + url))
                .given(oembedService).search(url);

        mockMvc.perform(get("/api/oembed").param("url", url))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("지원하지 않는 URL입니다: " + url));
    }

    @Test
    @DisplayName("Instagram URL → 501 Not Implemented with error message")
    void getOembed_instagram() throws Exception {
        String url = "https://www.instagram.com/p/BUawPlPF_Rx/";
        willThrow(new UnsupportedOperationException("Instagram oEmbed는 지원되지 않습니다."))
                .given(oembedService).search(url);

        mockMvc.perform(get("/api/oembed").param("url", url))
                .andExpect(status().isNotImplemented())
                .andExpect(jsonPath("$.error").value("Instagram oEmbed는 지원되지 않습니다."));
    }

    @Test
    @DisplayName("외부 API 오류 → 500 Internal Server Error")
    void getOembed_internalError() throws Exception {
        String url = "https://vimeo.com/20097015";
        willThrow(new RuntimeException("외부 API 오류"))
                .given(oembedService).search(url);

        mockMvc.perform(get("/api/oembed").param("url", url))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }
}
