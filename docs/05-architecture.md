# 패키지 구조

[← README](../README.md)

결제수단별로 패키지를 나눴습니다. 각 패키지 안에서 **Controller → Service → Client** 순서로 읽으면 흐름 전체가 보입니다. (단일 책임 원칙)

```
com.example.demo
├── card/                         카드결제
│   ├── controller/CardPaymentController       HTTP 요청 수신
│   ├── service/CardPaymentService             흐름 진행 (검증 → 주문 → VAN 승인)
│   ├── service/CardPaymentValidator           카드 입력값 검증
│   ├── client/VanClient                       VAN 승인 통신 (Mock)
│   ├── client/dto/VanApprove{Request,Response}  우리 서버 ↔ VAN
│   ├── dto/CardPayment{Request,Response}        화면/채널 ↔ 우리 서버
│   └── code/CardCompany
├── kakaopay/                     카카오페이
│   ├── controller/KakaopayPaymentController   결제준비 (+ EXTERNAL 승인·취소·실패)
│   ├── controller/KakaopayCallbackController  [INTERNAL] 결제창 → 우리 서버 콜백
│   ├── service/KakaopayService                흐름 진행 (ready / approve / cancel / fail)
│   ├── client/KakaopayClient                  카카오 API 통신만
│   ├── client/KakaopayProperties
│   ├── client/dto/Kakaopay{Ready,Approve}{Request,Response}   우리 서버 ↔ 카카오
│   └── dto/KakaopayPayment{Request,Response}, KakaopayExternalApproveRequest   화면/채널 ↔ 우리 서버
├── tosspay/                      토스페이 (kakaopay 와 같은 구조)
├── payment/                      결제수단 공통 (주문·이력·결과)
│   ├── code/         PayChannel, PayMethod, PaymentStatus, PaymentStep, ExternalPagePath
│   ├── code/converter/  enum ↔ DB 코드값 변환
│   ├── domain/       PaymentOrder (FIN_EPAY_ORD), PaymentStatement (FIN_EPAY_STM)
│   ├── repository/   PaymentOrderRepository, PaymentStatementRepository (JPA)
│   ├── service/      PaymentOrderService      주문 생성·조회·저장
│   │                 PaymentStatementService  처리 이력 기록·조회
│   │                 PaymentReturnUrlResolver 결제 후 이동할 URL 결정
│   └── controller/   결과 화면, 주문 조회 API, 외부 시뮬레이터 화면
├── menu/                         메뉴판 (MenuCatalog), 메뉴 화면
├── common/                       PaymentException, ApiExceptionHandler
└── config/                       RestClientConfig, ClientHttpRequestInterceptorCustom, AppProperties

resources
├── schema.sql                    FIN_EPAY_ORD, FIN_EPAY_STM DDL
├── templates/                    Thymeleaf 화면 (menu, payment, external/simulator)
└── static/
    ├── css/                      common.css, menu.css, payment.css
    └── external/                 채널 결과 페이지 (approve.html, cancel.html, fail.html)
```

**DTO 위치 규칙**
- `dto/` : 화면이나 채널과 우리 서버 사이 (`XxxPaymentRequest` / `Response`)
- `client/dto/` : 우리 서버와 PG·VAN 사이 (`KakaopayReadyRequest` 등)
