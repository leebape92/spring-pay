# spring-pay

카페 메뉴 주문을 예제로 **카드결제 · 카카오페이 · 토스페이**의 결제 흐름(준비 → 인증 → 승인)을 직접 구현해 보는 학습 프로젝트입니다.

이 프로젝트는 **결제 및 수납 도메인**, 그중 **간편결제와 카드결제** 업무를 맡게 되면서 결제가 실제로 어떤 순서로 오가는지 직접 구현해 보며 이해하려고 만들었습니다.
현재는 결제 **준비(생성)와 승인**까지 구현되어 있고, 취소·환불·정산·원장 생성은 앞으로 구현할 예정입니다.

## 문서

| # | 문서 | 내용 |
|---|---|---|
| 01 | [프로젝트 배경과 범위](docs/01-background.md) | 만든 이유, 공부하고 싶었던 주제, 구현 현황과 로드맵(취소·환불·정산·원장) |
| 02 | [Internal / External 채널 설계](docs/02-channel.md) | SFA 단일 시스템 vs 채널 → 기간계 → 대외계, 결제ID 전달, 카카오 리다이렉트 등록 |
| 03 | [외부 API 통신 관리](docs/03-external-api.md) | RestClientConfig 타임아웃·커넥션 풀, 패킷 로그 인터셉터 |
| 04 | [실행 방법과 설정](docs/04-setup.md) | 준비 사항(JDK, MySQL, 카카오 키), 실행 주소, application.yml 설정 |
| 05 | [패키지 구조](docs/05-architecture.md) | card / kakaopay / tosspay / payment 패키지와 클래스별 역할, DTO 위치 규칙 |
| 06 | [결제 흐름](docs/06-payment-flow.md) | 카드·카카오페이·토스페이 단계별 흐름, 금액 검증·중복 승인 방지 |
| 07 | [API 목록](docs/07-api.md) | INTERNAL / EXTERNAL 엔드포인트 표 |
| 08 | [DB 테이블과 코드값](docs/08-database.md) | FIN_EPAY_ORD, FIN_EPAY_STM 컬럼, 채널·결제수단·상태·단계 코드값 |
| 09 | [테스트 방법](docs/09-testing.md) | 카드 거절, 할부 제한, 결제창 취소, 중복 승인 등 테스트 시나리오 |
| 10 | [알려진 이슈](docs/10-known-issues.md) | 토스페이 API 키 발급 중단과 현재 상태, 다음 단계 |
| 11 | [코딩 규칙](docs/11-coding-convention.md) | return 변수 반환, jQuery, CSS 분리, record, Client/Service 이름 규칙 |

## 빠른 시작

```bash
./gradlew bootRun   # JDK 17, MySQL(localhost:3306) 필요. pay 스키마와 테이블은 시작 시 자동 생성
```

| 주소 | 설명 |
|---|---|
| http://localhost:8080/menu/list | **INTERNAL** 카페 메뉴 주문 |
| http://localhost:8080/external/simulator | **EXTERNAL** 채널(제휴사) 주문 시뮬레이터 |

자세한 준비 사항(카카오페이 키, 리다이렉트 도메인 등록 등)은 [실행 방법과 설정](docs/04-setup.md)을 참고하세요.
