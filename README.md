# 퍼플io 과제

URL을 입력받아 oEmbed 데이터를 수집하고 미리보기를 제공하는 서비스입니다.

## 아키텍처

```
Browser → Spring Boot Backend → YouTube / Vimeo / Twitter
```

## 기술 스택

- Java 17
- Spring Boot 3.2.5
- Spring Web (RestTemplate)
- Static HTML + Fetch API (프론트엔드)

## 실행 방법

```bash
./mvnw spring-boot:run
```

서버 실행 후 http://localhost:8080 접속

## API

```
GET /api/oembed?url={url}
```

## 지원 제공자

| 제공자 | 지원 여부 |
|--------|----------|
| YouTube | ✅ |
| Vimeo | ✅ |
| Twitter/X | ✅ |
| Instagram | ❌ |

## Instagram oEmbed 사용 불가 사유

Meta(Instagram)는 **2020년 10월** 이후 oEmbed API를 비공개화하였습니다.
현재는 Facebook 개발자 앱 심사 및 승인(`access_token`)이 없으면 사용이 불가하며,
기존에 공개되어 있던 `https://api.instagram.com/oembed` 엔드포인트는 더 이상 작동하지 않습니다.
