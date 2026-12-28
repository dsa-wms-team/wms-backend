package com.wms.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 오류 코드 목록 (기능명세서 1.3). 도메인별로 묶었다.
 *
 * <p>한 줄의 모양: 이름(HTTP 상태, 기본 문구)
 * <ul>
 *   <li>이름: 응답의 code 칸에 그대로 나간다. 화면이 이 값으로 분기하므로 바꾸면 프론트에도 알린다.</li>
 *   <li>상태: 400 입력 오류 · 401 로그인 필요 · 403 권한 없음 · 404 없음 · 409 업무 규칙 위반 · 500 서버 오류</li>
 *   <li>문구: 기본값. 수량·위치를 넣어야 하면 BusinessException에서 덮어쓴다.</li>
 * </ul>
 *
 * <p>사용법: throw new BusinessException(ErrorCode.NOT_FOUND, "상품을 찾을 수 없습니다");
 *
 * <p>여러 도메인이 같이 쓰는 코드는 주로 쓰는 곳에 두고, 주석에 다른 사용처를 적었다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ── 공통 (global) ─────────────────────────────
    // 입력값의 형식·범위 오류. @Valid 검사에 걸리면 자동으로 이 코드가 나간다
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "입력값을 확인하세요"),
    // 상품·위치·이력 등 찾는 대상이 없음
    NOT_FOUND(HttpStatus.NOT_FOUND, "대상을 찾을 수 없습니다"),
    // 명세에는 없다. 예상하지 못한 서버 오류용. 직접 던지지 않는다
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다"),

    // ── 인증·권한 (auth) ──────────────────────────
    // 토큰이 없거나 만료됨. 화면은 재발급을 한 번 시도하고, 실패하면 로그인 화면으로 간다
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "다시 로그인하세요"),
    // 아이디·비밀번호 불일치, 사용 중지 계정. 어느 쪽이 틀렸는지 알려 주지 않는다
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 맞지 않습니다"),
    // 로그인은 했지만 권한이 없음
    FORBIDDEN(HttpStatus.FORBIDDEN, "이 작업은 관리자만 할 수 있습니다"),

    // ── 사용자 (user) ─────────────────────────────
    // 마지막 SUPER_ADMIN을 중지하거나 역할을 낮추려 함
    LAST_SUPER_ADMIN(HttpStatus.CONFLICT, "마지막 최고 관리자는 변경할 수 없습니다"),

    // ── 분류·상품·위치 (catalog, warehouse) ───────
    // 코드·이름 중복. 사용자 아이디(user), 실사 상품 추가(stocktake), 중복 취소 요청(report)에도 쓴다
    DUPLICATE_CODE(HttpStatus.CONFLICT, "이미 있는 값입니다"),
    // 재고가 남은 상품·위치, 사용 중인 상품이 있는 분류를 중지하려 함
    IN_USE(HttpStatus.CONFLICT, "사용 중이라 중지할 수 없습니다"),
    // 사용 중지된 상품·위치·분류를 쓰려 함. 입고·이동·취소(inventory)에서도 쓴다
    INACTIVE_TARGET(HttpStatus.CONFLICT, "사용 중지된 대상입니다"),

    // ── 입고·출고·이동·취소 (inventory) ───────────
    // 출고·이동·취소할 만큼 재고가 없음. data 예: {"currentQty": 15}
    STOCK_SHORTAGE(HttpStatus.CONFLICT, "재고가 부족합니다"),
    // 피킹존 수량이 요청보다 적음. 화면은 확인 창을 띄우고, 확인하면 있는 만큼만 출고한다
    PICKING_SHORTAGE_CONFIRM(HttpStatus.CONFLICT, "피킹존 수량이 부족합니다"),
    // 적재율 80% 이상. 화면은 확인 창을 띄우고, 확인한 단계(CHECK/OVER)를 담아 다시 보낸다
    CAPACITY_CONFIRM_REQUIRED(HttpStatus.CONFLICT, "자리를 실제로 확인하세요"),
    // 특대(XL) 상품을 피킹존에 입고·이동하려 함
    XL_NOT_ALLOWED(HttpStatus.CONFLICT, "특대 상품은 피킹존에 둘 수 없습니다"),
    // 같은 요청 ID인데 내용이 다름 (내용까지 같으면 오류가 아니라 처음 결과를 돌려준다)
    REQUEST_ID_CONFLICT(HttpStatus.CONFLICT, "이미 처리된 요청과 내용이 다릅니다"),
    // 취소 규칙 위반(이미 취소됨, 실사 확정 전 거래 등). 신고함(report)의 취소 요청에도 쓴다
    CANCEL_NOT_ALLOWED(HttpStatus.CONFLICT, "취소할 수 없는 이력입니다"),

    // ── 재고실사 (stocktake) ──────────────────────
    // 실사 중이라 입고·출고·이동·취소, 상품·위치 사용 중지가 잠겨 있음
    WAREHOUSE_COUNTING(HttpStatus.CONFLICT, "재고실사 중이라 처리할 수 없습니다"),
    // 지금 상태에서 못 하는 동작 (예: 1차 마감 전에 2차 입력). 처리 끝난 신고(report)를 다시 처리할 때도 쓴다
    INVALID_STATE(HttpStatus.CONFLICT, "현재 상태에서는 할 수 없습니다");

    private final HttpStatus status;   // 응답의 HTTP 상태
    private final String message;      // 기본 문구
}
