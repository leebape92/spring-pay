# 실행 방법과 설정

[← README](../README.md)

## 준비

| 항목 | 내용 |
|---|---|
| JDK | 17 |
| DB | MySQL (localhost:3306). `pay` 스키마와 테이블은 서버 시작 시 자동 생성 |
| 카카오페이 | 개발자센터에서 Secret key(dev) 발급, 리다이렉트 도메인(`http://localhost:8080`) 등록 |
| 토스페이 | [알려진 이슈](10-known-issues.md) 참고 |

## 실행

```bash
./gradlew bootRun
```

| 주소 | 설명 |
|---|---|
| http://localhost:8080/ | 테스트 허브 |
| http://localhost:8080/menu/list | **INTERNAL** 카페 메뉴 주문 |
| http://localhost:8080/external/simulator | **EXTERNAL** 채널(제휴사) 주문 시뮬레이터 |

## 주요 설정 (`application.yml`)

| 키 | 설명 |
|---|---|
| `app.base-url` | PG 콜백 URL 을 만들 때 쓰는 우리 서버 주소 |
| `app.external.allowed-external-url-prefixes` | 채널 `externalUrl` 허용 목록 |
| `kakaopay.cid` / `kakaopay.secret-key` | 카카오페이 가맹점 코드(테스트: `TC0ONETIME`) / Secret key |
| `tosspay.api-key` | 토스페이 가맹점 API 키 |

> 시크릿 키는 운영 전에 환경변수(예: `${KAKAOPAY_SECRET_KEY}`)로 옮기고 Git 에 올리지 않도록 합니다.
