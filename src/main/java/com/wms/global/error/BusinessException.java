package com.wms.global.error;

import lombok.Getter;

/**
 * 업무 규칙 위반은 모두 이 예외로 던진다. 응답 변환은 GlobalExceptionHandler가 한다.
 * RuntimeException이라 @Transactional 안에서 던지면 자동으로 롤백된다.
 *
 * <pre>
 * throw new BusinessException(ErrorCode.NOT_FOUND, "상품을 찾을 수 없습니다");
 * throw new BusinessException(ErrorCode.STOCK_SHORTAGE, "재고 부족: 현재 15개", Map.of("currentQty", 15));
 * </pre>
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object data; // 응답의 data 칸. 없으면 null

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage(), null);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        this(errorCode, message, null);
    }

    public BusinessException(ErrorCode errorCode, String message, Object data) {
        super(message);
        this.errorCode = errorCode;
        this.data = data;
    }
}
