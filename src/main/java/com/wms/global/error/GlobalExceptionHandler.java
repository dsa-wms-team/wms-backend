package com.wms.global.error;

import com.wms.global.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 컨트롤러에서 난 예외를 ApiResponse 형식으로 바꾼다. 컨트롤러에서는 try-catch를 쓰지 않는다.
 * ResponseEntityExceptionHandler를 상속해 404·405·잘못된 JSON 같은 스프링 기본 오류도 같은 형식이 된다.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusiness(BusinessException e) {
        return response(e.getErrorCode(), e.getMessage(), e.getData());
    }

    // @PreAuthorize 거부. 따로 잡지 않으면 아래 Exception 처리에 걸려 500이 된다.
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDenied(AccessDeniedException e) {
        return response(ErrorCode.FORBIDDEN, ErrorCode.FORBIDDEN.getMessage(), null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Object>> handleAuthentication(AuthenticationException e) {
        return response(ErrorCode.UNAUTHORIZED, ErrorCode.UNAUTHORIZED.getMessage(), null);
    }

    // DB의 UNIQUE·CHECK 제약에 걸린 예외는 여기서 500이 된다.
    // 중복처럼 사용자에게 알려야 하는 경우는 서비스에서 먼저 확인해 BusinessException을 던진다.
    // 두 요청이 동시에 들어와 그 확인을 통과할 수 있는 곳은 제약 위반을 잡아 바꾼다.

    // 예상 못 한 오류: 원인은 로그에만 남기고 화면에는 내부 정보를 보내지 않는다.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleUnexpected(Exception e) {
        log.error("처리하지 못한 예외", e);
        return response(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage(), null);
    }

    // @Valid 검증 실패: DTO에 적은 첫 번째 문구를 보여 준다.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse(ErrorCode.VALIDATION_ERROR.getMessage());
        return ResponseEntity.status(status).headers(headers)
                .body(ApiResponse.fail(ErrorCode.VALIDATION_ERROR, message, null));
    }

    // 그 밖의 스프링 기본 오류. HTTP 상태는 그대로 두고 본문만 바꾼다.
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorCode code = status.value() == HttpStatus.NOT_FOUND.value() ? ErrorCode.NOT_FOUND
                : status.is5xxServerError() ? ErrorCode.INTERNAL_ERROR
                : ErrorCode.VALIDATION_ERROR;
        return ResponseEntity.status(status).headers(headers)
                .body(ApiResponse.fail(code, code.getMessage(), null));
    }

    private ResponseEntity<ApiResponse<Object>> response(ErrorCode code, String message, Object data) {
        return ResponseEntity.status(code.getStatus()).body(ApiResponse.fail(code, message, data));
    }
}
