# 알려진 이슈

[← README](../README.md)

## 토스페이 API 키

- 토스페이(`pay.toss.im`) 직연동은 가맹점 API 키 신규 발급이 중단되었습니다 (11월 이후, `application.yml` 주석 참고).
- 토스페이먼츠 개발자센터 키(`test_ck_...`, `test_sk_...`)는 다른 서비스(`api.tosspayments.com`)용이라 이 코드에서는 "가맹점 정보를 찾을 수 없음" 오류가 납니다.
- **현재 상태:** `TosspayClient` 결제생성 URL 을 `https://pay.toss.im/payfront/demo/payments` 로, `TosspayService` 의 apiKey 를 빈 값으로 바꿔 둔 상태입니다.
  이 주소는 토스가 제공하는 **데모 웹 페이지**라 서버에서 JSON API 로 호출하면 정상 응답이 오지 않을 수 있습니다. 데모 페이지는 브라우저로 열어 결제창 흐름을 눈으로 확인하는 용도로 사용합니다.
- **다음 단계 후보:** 토스페이먼츠(`api.tosspayments.com`) 방식으로 연동 변경
  - 브라우저: 클라이언트 키로 JS SDK 결제창 호출
  - 서버: 시크릿 키 Basic 인증으로 `POST /v1/payments/confirm`
