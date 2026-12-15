# 결제 흐름

[← README](../README.md)

## 카드결제

```
카드 정보 검증 → 주문 생성(금액 확정) → 할부 가능 금액 검증 → VAN 승인(Mock) → 주문 승인 + 이력(20 승인)
→ INTERNAL: /payment/result
→ EXTERNAL: 외부주소/approve.html?orderId=...
```

## 카카오페이

```
[ready]   주문 생성 → 카카오 결제준비(tid 수신) → 주문에 tid 저장 + 이력(10 준비) → 결제창 URL 반환
[결제창]  고객 인증
[approve] INTERNAL: 카카오 → /kakaopay/{orderId}/approve?pg_token= → 우리 서버가 승인
          EXTERNAL: 카카오 → 외부주소/approve.html?pg_token= → 채널이 POST /api/external/kakaopay/approve
          → tid + pg_token 으로 승인 → 금액 검증 → 주문 승인 + 이력(20 승인)
```

## 토스페이

```
[ready]   주문 생성 → 토스 결제생성(payToken 수신, autoExecute=false) → 이력(10 준비) → checkoutPage 반환
[결제창]  고객 인증
[approve] INTERNAL: 토스 → /tosspay/{orderId}/approve?status=PAY_APPROVED&orderNo= → 우리 서버가 execute
          EXTERNAL: 토스 → 외부주소/approve.html?status=&orderNo= → 채널이 POST /api/external/tosspay/approve
          → payToken 으로 execute → 금액 검증 → 주문 승인 + 이력(20 승인)
```

## 공통 원칙

- **금액은 서버가 계산합니다.** 화면에서 받은 가격은 쓰지 않고 `메뉴판 단가 × 수량`으로 계산합니다.
- **승인 금액을 검증합니다.** PG 승인 응답 금액이 주문 금액과 다르면 FAILED 처리합니다.
- **중복 승인을 막습니다.** 승인·취소·실패는 `SELECT ... FOR UPDATE` 로 주문을 잠그고 처리합니다. 새로고침으로 두 번 들어와도 두 번째는 건너뜁니다.
