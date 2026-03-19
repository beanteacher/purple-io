# purple-io — 프로젝트 AGENTS.md

## 프로젝트 개요

URL을 입력받아 oEmbed 데이터를 수집하고 미리보기를 제공하는 서비스.
`Browser → Spring Boot Backend → YouTube / Vimeo / Twitter / Instagram`

---

## 기술 스택

| 기술 | 역할 |
|------|------|
| Java 17 | 메인 언어 |
| Spring Boot 3.x | 백엔드 프레임워크 |
| Spring Web (RestTemplate) | 외부 oEmbed API 호출 |
| Static HTML + Fetch API | 프론트엔드 (별도 프레임워크 없음) |

---

## 패키지 구조

```
com.purpleio.oembed
├── OembedApplication.java
├── config/
│   └── AppConfig.java              (RestTemplate 빈)
├── controller/
│   └── OembedController.java
├── service/
│   ├── OembedService.java
│   └── impl/OembedServiceImpl.java
├── dto/
│   └── OembedDto.java              (inner record: Request, Response)
└── exception/
    └── GlobalExceptionHandler.java
```

---

## oEmbed 지원 제공자

| 제공자 | 엔드포인트 | 비고 |
|--------|-----------|------|
| YouTube | `https://www.youtube.com/oembed?url={url}&format=json` | 정상 지원 |
| Vimeo | `https://vimeo.com/api/oembed.json?url={url}` | 정상 지원 |
| Twitter/X | `https://publish.twitter.com/oembed?url={url}` | 지원 (불안정할 수 있음) |
| Instagram | — | **사용 불가** — Meta 개발자 앱 승인 필요 (Graph API). 일반 공개 oEmbed 엔드포인트 폐지됨. |

---

## API 설계

```
GET  /api/oembed?url={url}   → OembedDto.Response (JSON)
GET  /                        → index.html (정적 프론트엔드)
```

### 응답 포맷

```json
{
  "type": "video",
  "title": "...",
  "authorName": "...",
  "thumbnailUrl": "...",
  "html": "<iframe ...>",
  "providerName": "YouTube",
  "width": 480,
  "height": 270
}
```

---

## 코드 컨벤션 (persona/backend_developer 기준)

- Controller: 요청 수신 + 응답 반환만
- Service: 비즈니스 로직 (oEmbed URL 판별 + HTTP 호출)
- DTO: `OembedDto.java` 내 inner record (`Request`, `Response`)
- record immutable — Setter/Lombok @Builder 금지
- Entity → Record 변환: `static from()` 팩토리 메서드

---

## Git 규칙

- **git push 자동 실행 금지** — 사용자 승인 후에만 실행
- commit은 자유롭게 수행 가능
- 브랜치: `main`

---

## 주의사항

1. Instagram oEmbed는 사용 불가 — README에 사유 명시
2. 외부 oEmbed API 호출 실패 시 적절한 에러 메시지 반환 (500 → 사용자 친화적 응답)
3. CORS 설정 — 같은 도메인에서 서빙하므로 별도 설정 불필요
