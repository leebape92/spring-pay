-- =====================================================================
-- 전자결제 테이블 (서버 시작 시 spring.sql.init 으로 실행, 이미 있으면 건너뜀)
-- =====================================================================

-- ---------------------------------------------------------------------
-- FIN_EPAY_ORD : 전자결제 주문 (주문 1건 = 1행, 현재 상태를 보관)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS FIN_EPAY_ORD (
    ORD_ID          VARCHAR(30)   NOT NULL                COMMENT '주문번호 (ORD+yyyyMMddHHmmssSSS+랜덤3)',
    CHNL_CD         VARCHAR(1)    NOT NULL                COMMENT '채널코드 (I:자사, E:외부제휴)',
    PAY_MTHD_CD     VARCHAR(2)    NOT NULL                COMMENT '결제수단코드 (01:카드, 02:카카오페이, 03:토스페이)',
    MENU_ID         VARCHAR(30)   NOT NULL                COMMENT '메뉴ID',
    ITEM_NM         VARCHAR(100)  NOT NULL                COMMENT '상품명',
    UNIT_PRC        INT           NOT NULL                COMMENT '단가',
    ORD_QTY         INT           NOT NULL                COMMENT '수량',
    TOT_AMT         INT           NOT NULL                COMMENT '결제금액 (단가 x 수량)',
    USER_ID         VARCHAR(50)                           COMMENT '사용자ID (외부채널은 제휴사코드)',
    PTNR_CD         VARCHAR(30)                           COMMENT '제휴사코드 (외부채널)',
    PTNR_ORD_NO     VARCHAR(50)                           COMMENT '제휴사 주문번호 (외부채널)',
    EXT_URL         VARCHAR(500)                          COMMENT '제휴사 주소 (외부채널)',
    STAT_CD         VARCHAR(2)    NOT NULL                COMMENT '결제상태 (10:대기, 20:완료, 30:취소, 90:실패)',
    PG_TID          VARCHAR(100)                          COMMENT 'PG 거래키 (카카오 tid / 토스 payToken)',
    APRV_NO         VARCHAR(50)                           COMMENT '승인번호 (카카오 aid / 토스 transactionId / VAN 승인번호)',
    APRV_DTM        DATETIME                              COMMENT '승인일시',
    FAIL_RSN        VARCHAR(500)                          COMMENT '실패/취소 사유',
    MASK_CARD_NO    VARCHAR(30)                           COMMENT '마스킹 카드번호',
    INSTL_MM        INT                                   COMMENT '할부개월 (0:일시불)',
    REG_DTM         DATETIME      NOT NULL                COMMENT '등록일시',
    UPD_DTM         DATETIME      NOT NULL                COMMENT '수정일시',
    PRIMARY KEY (ORD_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='전자결제 주문';

-- ---------------------------------------------------------------------
-- FIN_EPAY_STM : 전자결제 처리 이력 (준비/승인/취소/실패 단계가 실행될 때마다 1행)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS FIN_EPAY_STM (
    STM_SEQ         BIGINT        NOT NULL AUTO_INCREMENT COMMENT '이력 일련번호',
    ORD_ID          VARCHAR(30)   NOT NULL                COMMENT '주문번호 (FIN_EPAY_ORD.ORD_ID)',
    PAY_CO_CD       VARCHAR(2)    NOT NULL                COMMENT '페이사코드 (01:카드(VAN), 02:카카오페이, 03:토스페이)',
    STEP_CD         VARCHAR(2)    NOT NULL                COMMENT '처리단계 (10:결제준비, 20:결제승인, 30:결제취소, 90:결제실패)',
    CHNL_CD         VARCHAR(1)    NOT NULL                COMMENT '채널코드 (I:자사, E:외부제휴)',
    RSLT_CD         VARCHAR(1)    NOT NULL                COMMENT '처리결과 (S:성공, F:실패)',
    RSLT_MSG        VARCHAR(500)                          COMMENT '처리결과 메시지 (실패 사유 등)',
    TRX_AMT         INT           NOT NULL                COMMENT '거래금액',
    PG_TID          VARCHAR(100)                          COMMENT 'PG 거래키 (카카오 tid / 토스 payToken)',
    PG_TOKEN        VARCHAR(100)                          COMMENT 'PG 인증값 (카카오 pg_token / 토스 status)',
    APRV_NO         VARCHAR(50)                           COMMENT '승인번호 (카카오 aid / 토스 transactionId / VAN 승인번호)',
    APRV_DTM        DATETIME                              COMMENT '승인일시',
    MASK_CARD_NO    VARCHAR(30)                           COMMENT '마스킹 카드번호 (카드)',
    INSTL_MM        INT                                   COMMENT '할부개월 (카드)',
    REG_DTM         DATETIME      NOT NULL                COMMENT '등록일시',
    PRIMARY KEY (STM_SEQ),
    KEY IDX_FIN_EPAY_STM_01 (ORD_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='전자결제 처리 이력';
