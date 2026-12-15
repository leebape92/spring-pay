# Internal / External 채널 설계

[← README](../README.md)

Internal 과 External 을 나눈 이유는 결제가 **어디에서 시작되느냐**에 따라 처리 경로가 달라지기 때문입니다.

## INTERNAL : 단일 시스템 안에서 결제

SFA 시스템 안에 결제 기능이 들어가 있는 경우입니다. 결제를 요청한 시스템이 PG 결과까지 직접 받아서 처리할 수 있습니다.

```
SFA 시스템(결제 기능 포함) ──→ 대외계 ──→ PG(카카오페이/토스페이)
        ↑                                       │
        └──────── 결제창 완료 후 SFA 로 바로 돌아옴 ┘
```

- PG 결제창이 끝나면 **우리 서버 콜백**(`/kakaopay/{orderId}/approve`)으로 돌아옵니다.
- 우리 서버가 그 자리에서 바로 승인 API 를 호출합니다.
- 프로젝트 화면: `/menu/list` (카페 메뉴 주문)

## EXTERNAL : 채널에서 결제

채널(앱, 제휴사 등)에서 결제가 시작되는 경우입니다. 이때는 외부 통신으로 들어와야 하고, 아래 순서로 진행됩니다.

```
채널 ──→ 기간계 ──→ 대외계 ──→ PG
  ↑        │
  └ 결제ID ┘  (기간계에서 발급한 결제ID(orderId)를 채널에 돌려줌)
```

- 채널은 결제 요청 후 기간계에서 발생한 **결제ID(orderId)를 받아서 보관**해야 합니다.
- PG 결제창이 끝나면 고객은 **채널 페이지**(`외부주소 + /approve.html`)로 돌아갑니다.
- 채널이 받은 인증값(카카오 `pg_token`, 토스 `status`)과 결제ID를 기간계 승인 API 로 넘겨 승인합니다.
- 프로젝트 화면: `/external/simulator` (채널 역할), `static/external/*.html` (채널 결과 페이지 역할)

## 코드에서 구분하는 방법

채널이 달라도 PG 호출(준비·승인) 로직은 같습니다. 그래서 서비스를 복제하지 않고 `PayChannel` 코드값 하나로 구분합니다.

| | INTERNAL (`I`) | EXTERNAL (`E`) |
|---|---|---|
| 진입 API | `/api/{card\|kakaopay\|tosspay}/...` | `/api/external/{card\|kakaopay\|tosspay}/...` |
| PG 결제창 이후 돌아오는 곳 | 우리 콜백 `/kakaopay/{orderId}/approve` | 채널 페이지 `외부주소/approve.html` |
| 승인 요청 주체 | 우리 서버 (콜백에서 바로) | 채널 → `POST /api/external/kakaopay/approve` |
| 결과 확인 | `/payment/result` 화면 | `GET /api/external/payments/{orderId}` 재조회 |

돌아오는 주소는 `KakaopayService.ready()`, `TosspayService.ready()`에서 채널별로 셋팅합니다.

```java
if (channel == PayChannel.EXTERNAL) {
    String externalUrl = order.getExternalUrl();
    approvalUrl = externalUrl + ExternalPagePath.APPROVE;   // /approve.html
    cancelUrl   = externalUrl + ExternalPagePath.CANCEL;    // /cancel.html
    failUrl     = externalUrl + ExternalPagePath.FAIL;      // /fail.html
} else {
    String callbackBase = appProperties.url("/kakaopay/" + order.getOrderId());
    approvalUrl = callbackBase + "/approve";
    ...
}
```

> **카카오페이 리다이렉트 등록**
> `approval_url`, `cancel_url`, `fail_url` 로 쓰는 도메인은 **카카오페이 개발자센터에 등록**되어 있어야 합니다.
> 채널(외부) 도메인으로 돌려보내려면 그 도메인도 등록해야 합니다.

> **채널 주소 검증**
> 채널이 넘긴 `externalUrl` 은 `application.yml` 의 `app.external.allowed-external-url-prefixes` 에 있는 주소만 허용합니다 (오픈 리다이렉트 방지).
