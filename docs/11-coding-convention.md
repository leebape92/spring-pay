# 코딩 규칙

[← README](../README.md)

| 규칙 | 예 |
|---|---|
| `return` 은 변수만 반환 | `return response;` (`return new Xxx(...)` 사용 안 함) |
| 화면 스크립트는 jQuery, 화살표 함수 사용 안 함 | `$('#btnPay').on('click', function() { ... })` |
| CSS 는 HTML 에 두지 않고 `static/css/` 파일로 분리 | `common.css`, `menu.css`, `payment.css` |
| 요청·응답 DTO 는 `record` 사용, 상태가 바뀌는 엔티티는 일반 클래스 | `KakaopayPaymentRequest` (record) / `PaymentOrder` (class) |
| 외부 통신은 `Client`, 업무 흐름은 `Service` | `KakaopayClient` / `KakaopayService` |
| 카드번호·비밀번호·시크릿 키는 로그에 남기지 않음 | `CardPaymentRequest.toString()` 재정의, Authorization 헤더 마스킹 |
