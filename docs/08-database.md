# DB 테이블과 코드값

[← README](../README.md)

## DB 테이블

테이블은 `resources/schema.sql` 로 직접 관리합니다 (`CREATE TABLE IF NOT EXISTS`, JPA `ddl-auto: none`).

### `FIN_EPAY_ORD` : 전자결제 주문

주문 1건 = 1행. 주문의 **현재 상태**를 보관합니다.

| 컬럼 | 설명 |
|---|---|
| `ORD_ID` | 주문번호(결제ID). `ORD` + yyyyMMddHHmmssSSS + 랜덤 3자리 |
| `CHNL_CD` / `PAY_MTHD_CD` / `STAT_CD` | 채널 / 결제수단 / 결제상태 코드 |
| `MENU_ID`, `ITEM_NM`, `UNIT_PRC`, `ORD_QTY`, `TOT_AMT` | 주문 상품과 금액 |
| `PTNR_CD`, `PTNR_ORD_NO`, `EXT_URL` | 외부 채널 정보 |
| `PG_TID` | PG 거래키 (카카오 tid / 토스 payToken) |
| `APRV_NO`, `APRV_DTM` | 승인번호, 승인일시 |
| `FAIL_RSN`, `MASK_CARD_NO`, `INSTL_MM` | 실패 사유, 마스킹 카드번호, 할부개월 |

### `FIN_EPAY_STM` : 전자결제 처리 이력

준비·승인·취소·실패 단계가 **실행될 때마다 1행씩 추가**합니다 (수정하지 않음).

| 컬럼 | 설명 |
|---|---|
| `STM_SEQ` | 이력 일련번호 |
| `ORD_ID` | 주문번호 |
| `PAY_CO_CD` | 페이사 코드 |
| `STEP_CD` | 처리 단계 |
| `RSLT_CD`, `RSLT_MSG` | 처리 결과 (S/F), 메시지 |
| `PG_TID`, `PG_TOKEN` | PG 거래키, PG 인증값 (카카오 pg_token / 토스 status) |
| `APRV_NO`, `APRV_DTM`, `TRX_AMT` | 승인번호, 승인일시, 거래금액 |

예) 카카오페이 정상 결제 → 이력 2건 (`10 준비 S` → `20 승인 S`). 결과 화면(`/payment/result`) 아래쪽에서 바로 확인할 수 있습니다.

## 코드값

enum 이름이 아니라 코드값으로 DB 에 저장합니다 (`payment/code/converter`).

| 구분 | 코드 |
|---|---|
| 채널 `PayChannel` | `I` 자사 / `E` 외부제휴 |
| 결제수단·페이사 `PayMethod` | `01` 카드 / `02` 카카오페이 / `03` 토스페이 |
| 결제상태 `PaymentStatus` | `10` 대기 / `20` 완료 / `30` 취소 / `90` 실패 |
| 처리단계 `PaymentStep` | `10` 결제준비 / `20` 결제승인 / `30` 결제취소 / `90` 결제실패 |
| 카드사 `CardCompany` | `01` 신한 / `02` 국민 / `03` 현대 / `04` 삼성 / `05` 롯데 |
