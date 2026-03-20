# purple-io — oEmbed 미리보기 서비스

URL을 입력하면 해당 플랫폼의 oEmbed 데이터를 조회하고, 썸네일·임베드·원본 JSON을 반환하는 Spring Boot 기반 서비스입니다.

---

## 실행 방법

```bash
./mvnw spring-boot:run
```

`http://localhost:8080` 접속

---

## API

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/v1/oembed?url={url}` | oEmbed 데이터 조회 |

### 응답 예시

```json
{
  "type": "video",
  "title": "Sample Video",
  "authorName": "Author",
  "providerName": "YouTube",
  "thumbnailUrl": "https://...",
  "html": "<iframe ...>",
  "width": 480,
  "height": 270,
  "originalUrl": "https://www.youtube.com/watch?v=..."
}
```

### 지원 플랫폼

앱 시작 시 [oembed.com/providers.json](https://oembed.com/providers.json)을 로드하여 **500개 이상의 플랫폼**을 동적으로 지원합니다.
providers.json에 등록되지 않은 플랫폼도 HTML oEmbed Discovery를 통해 자동 대응합니다.

| 플랫폼 | 지원 여부 |
|--------|----------|
| YouTube, Vimeo, Twitter/X 등 500+ | ✅ providers.json |
| oEmbed `<link>` 태그를 포함한 모든 사이트 | ✅ HTML Discovery |
| Instagram | ❌ (Meta 정책으로 access_token 필요) |

### Instagram oEmbed 미지원 사유

Meta(Instagram)는 **2020년 10월** 이후 oEmbed API를 비공개화하였습니다.
providers.json에 등록되어 있으나 실제 API 호출 시 인증이 필요하므로, 의미 있는 오류를 반환하기 위해 명시적으로 차단합니다.

---

## Provider 처리 흐름

```
URL 입력
  │
  ▼
@Order(1) InstagramOembedProvider    → instagram.com 포함 시 즉시 예외
  │
  ▼
@Order(2) ProvidersJsonOembedProvider → oembed.com/providers.json scheme 매칭
  │ (매칭 실패)
  ▼
@Order(3) HtmlDiscoveryOembedProvider → 페이지 HTML의 <link> 태그 파싱
  │ (파싱 실패)
  ▼
IllegalStateException (지원하지 않는 URL)
```

---

## 적용 디자인 패턴

### 1. Strategy Pattern

**위치:** `provider/OembedProvider.java`

각 Provider를 독립된 전략 객체로 분리합니다.
`OembedProvider` 인터페이스를 통해 플랫폼별 구현을 캡슐화하여,
새로운 Provider 추가 시 기존 코드를 수정하지 않아도 됩니다. **(OCP)**

```
OembedProvider (interface)
├── supports(String url): boolean
└── buildOembedUrl(String url): String
```

---

### 2. Template Method Pattern

**위치:** `provider/AbstractOembedProvider.java`

`buildOembedUrl`의 공통 흐름(resolveOembedUrl 호출 → 검증)을 부모 클래스에 정의하고,
실제 URL 해석 방법만 서브클래스에 위임합니다.

```
AbstractOembedProvider
├── buildOembedUrl(url)      ← 템플릿 메서드 (final)
└── resolveOembedUrl(url)    ← abstract: 서브클래스 구현
      Optional<String>
```

- `ProvidersJsonOembedProvider`: providers.json scheme 매칭으로 엔드포인트 반환
- `HtmlDiscoveryOembedProvider`: HTML fetch 후 `<link>` 태그 파싱으로 URL 반환

---

### 3. Factory Method Pattern

**위치:** `provider/OembedProviderFactory.java`

URL을 받아 적합한 `OembedProvider`를 반환하는 팩토리입니다.
Spring이 `List<OembedProvider>`를 `@Order` 순서에 따라 주입하므로
`supports()` 순회 시 우선순위가 보장됩니다.

```
OembedProviderFactory
└── getProvider(url) → OembedProvider
```

| Provider | @Order | 역할 |
|----------|--------|------|
| InstagramOembedProvider | 1 | 명시적 거부 |
| ProvidersJsonOembedProvider | 2 | 동적 매칭 (500+ 플랫폼) |
| HtmlDiscoveryOembedProvider | 3 | HTML Discovery fallback |

---

### 4. Singleton Pattern

**위치:** 모든 `@Component`, `@Service`, `@RestController` 클래스

Spring IoC 컨테이너가 각 빈을 단일 인스턴스로 관리합니다.
`ProvidersJsonLoader`는 `@PostConstruct`로 시작 시 1회 로드 후 메모리에 캐싱되어 재사용됩니다.

```java
@PostConstruct
public void load() {
    // 앱 시작 시 1회 실행 — 이후 동일 인스턴스 재사용 (Singleton)
}
```

---

### 5. DTO Pattern

**위치:** `dto/OembedDto.java`, `dto/ProvidersJsonDto.java`

- `ProvidersJsonDto`: providers.json 역직렬화 전용 내부 DTO
- `OembedDto.RawResponse`: 외부 oEmbed API 응답 역직렬화 및 클라이언트 응답 겸용 (`@JsonIgnoreProperties`로 미사용 필드 무시)

---

## 패키지 구조

```
com.purpleio.oembed
├── controller
│   └── OembedController.java
├── service
│   └── OembedService.java
├── provider
│   ├── OembedProvider.java                   # Strategy interface
│   ├── AbstractOembedProvider.java           # Template Method
│   ├── OembedProviderFactory.java            # Factory Method
│   ├── ProvidersJsonLoader.java              # providers.json 로드 & 캐싱
│   └── impl/
│       ├── InstagramOembedProvider.java      # 명시적 거부
│       ├── ProvidersJsonOembedProvider.java  # 동적 매칭
│       └── HtmlDiscoveryOembedProvider.java  # HTML Discovery fallback
├── dto
│   ├── OembedDto.java                        # RawResponse (역직렬화 + 클라이언트 응답 겸용)
│   └── ProvidersJsonDto.java                 # providers.json 역직렬화 전용
├── exception
│   └── GlobalExceptionHandler.java
└── config
    └── AppConfig.java
```

---

## 기술 스택

- Java 17
- Spring Boot 3.2.5
- Lombok
- Jackson (spring-boot-starter-web 포함)
- Static HTML + Fetch API (프론트엔드)
