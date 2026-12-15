# 외부 API 통신 관리

[← README](../README.md)

카카오페이·토스페이 같은 외부 API 요청과 응답을 한곳에서 관리하기 위해 두 클래스를 만들었습니다.

## `RestClientConfig` : 통신 설정

```
[요청 흐름] (실행 순서: 바깥 → 안쪽)
RestClient → 인터셉터(패킷 로그) → BufferingClientHttpRequestFactory
           → HttpComponentsClientHttpRequestFactory → Apache CloseableHttpClient(커넥션 풀) → 서버

[코드 작성 순서] (생성 순서: 안쪽 → 바깥)
각 객체가 앞에서 만든 객체를 감싸는 구조라서, 가장 안쪽(Apache 설정)부터 만들고 마지막에 RestClient 를 만듭니다.
```

| 설정 | 값 | 이유 |
|---|---|---|
| Connect Timeout | 3초 | 서버와 TCP 연결을 맺기까지 대기 시간 제한 |
| Response Timeout | 5초 | 응답이 안 와서 스레드가 무한정 묶이는 것 방지 |
| Connection Request Timeout | 2초 | 커넥션 풀이 가득 찼을 때 대기 시간 제한 |
| Max Conn Total / Per Route | 200 / 50 | Apache 기본값(25 / 5)은 동시 요청에 부족. 한 PG 가 느려져도 다른 PG 에 영향이 덜 가도록 도메인별 제한 |
| Validate After Inactivity | 2초 | 오래 쉰 커넥션 재사용 전 유효성 검사 |
| Evict Idle Connections | 30초 | 상대 서버가 끊은 커넥션을 풀에서 제거 |
| BufferingClientHttpRequestFactory | - | 인터셉터에서 응답 바디를 읽어도 본 로직에서 다시 읽을 수 있게 메모리에 캐싱 |

## `ClientHttpRequestInterceptorCustom` : 요청·응답 패킷 로그

모든 외부 API 호출이 이 인터셉터를 거치면서 URL, 헤더, 요청 바디, 응답 상태·헤더·바디를 로그로 남깁니다.

- Authorization 헤더(카카오 `SECRET_KEY`)는 `****` 로 마스킹합니다.
- `log.debug` 는 기본 로그 레벨(INFO)에서는 출력되지 않습니다. 보려면 `application.yml` 에 아래를 추가합니다.
  ```yaml
  logging:
    level:
      com.example.demo.config.ClientHttpRequestInterceptorCustom: debug
  ```
