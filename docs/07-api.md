# API 목록

[← README](../README.md)

| 결제수단 | INTERNAL | EXTERNAL |
|---|---|---|
| 카드 | `POST /api/card/pay` | `POST /api/external/card/pay` |
| 카카오페이 | `POST /api/kakaopay/ready`<br>콜백 `GET /kakaopay/{orderId}/approve · cancel · fail` | `POST /api/external/kakaopay/ready`<br>`POST /api/external/kakaopay/approve · cancel · fail` |
| 토스페이 | `POST /api/tosspay/ready`<br>콜백 `GET /tosspay/{orderId}/approve · cancel` | `POST /api/external/tosspay/ready`<br>`POST /api/external/tosspay/approve · cancel` |
| 공통 | 결과 화면 `GET /payment/result?orderId=`<br>조회 `GET /api/payments/{orderId}` | 조회 `GET /api/external/payments/{orderId}` |

오류 응답은 공통으로 `{ "message": "..." }` 형식입니다 (`ApiExceptionHandler`).
