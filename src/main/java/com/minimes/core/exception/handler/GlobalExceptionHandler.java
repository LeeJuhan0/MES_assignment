package com.minimes.core.exception.handler;

import com.minimes.core.exception.ClientErrorException;
import com.minimes.core.exception.ServerErrorException;
import com.minimes.core.exception.code.ClientErrorCode;
import com.minimes.core.exception.code.ErrorCode;
import com.minimes.core.exception.code.ErrorType;
import com.minimes.core.exception.code.ServerErrorCode;
import com.minimes.core.response.ApiResponse;
import com.minimes.core.response.ErrorBody;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** 예외를 실패 응답 봉투로 변환 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 요청이나 상태가 원인인 예외, 경고 로그만 남긴다 */
    @ExceptionHandler(ClientErrorException.class)
    public ResponseEntity<ApiResponse<Void>> handleClientError(ClientErrorException e) {
        log.warn("[{}] {}", e.getErrorCode().name(), e.getMessage());
        return respond(e.getErrorCode(), e.getDetails());
    }

    /** 서버가 원인인 예외, 원인과 함께 오류 로그를 남긴다 */
    @ExceptionHandler(ServerErrorException.class)
    public ResponseEntity<ApiResponse<Void>> handleServerError(ServerErrorException e) {
        log.error("[{}] {}", e.getErrorCode().name(), e.getMessage(), e);
        return respond(e.getErrorCode(), e.getDetails());
    }

    /** 요청 본문 검증 실패, 필드별 사유 포함 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalid(MethodArgumentNotValidException e) {
        List<Object> details = e.getBindingResult().getFieldErrors().stream()
                .<Object>map(
                        error -> Map.of("field", error.getField(), "reason", String.valueOf(error.getDefaultMessage())))
                .toList();
        return respond(ClientErrorCode.VALIDATION_FAILED, details);
    }

    /** 읽을 수 없는 본문, 형식이 다른 값, 누락된 쿼리 */
    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleUnreadable(Exception e) {
        return respond(ClientErrorCode.VALIDATION_FAILED, List.of());
    }

    /** 없는 경로 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NoResourceFoundException e) {
        return respond(ClientErrorCode.NOT_FOUND, List.of());
    }

    /** 처리하지 못한 예외, 로그 남기고 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnknown(Exception e) {
        log.error("처리하지 못한 예외", e);
        return respond(ServerErrorCode.INTERNAL_ERROR, List.of());
    }

    private ResponseEntity<ApiResponse<Void>> respond(ErrorCode code, List<Object> details) {
        ErrorBody body = new ErrorBody(code.name(), code.getMessage(), details);
        return ResponseEntity.status(toHttpStatus(code.getType())).body(ApiResponse.fail(body));
    }

    private HttpStatus toHttpStatus(ErrorType type) {
        return switch (type) {
            case INVALID_INPUT -> HttpStatus.BAD_REQUEST;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case CONFLICT -> HttpStatus.CONFLICT;
            case INTERNAL -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
