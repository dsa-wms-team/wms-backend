package com.wms.global.response;

import com.wms.global.error.ErrorCode;

/**
 * 모든 API의 공통 응답 형식 (기능명세서 1.2).
 * 성공이든 실패든 success · code · message · data 네 칸을 돌려준다.
 */
public record ApiResponse<T>(boolean success, String code, String message, T data) {

    public static <T> ApiResponse<T> ok(T data) {
        return ok("요청을 처리했습니다", data);
    }

    // 화면에 그대로 띄울 문구가 있을 때 쓴다. 예: ApiResponse.ok("입고했습니다", result)
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, "OK", message, data);
    }

    // data에는 화면이 다음 행동에 쓸 값을 담는다. 예: 재고 부족 시 {"currentQty": 15}
    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message, T data) {
        return new ApiResponse<>(false, errorCode.name(), message, data);
    }
}
