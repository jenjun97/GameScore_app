package com.gamescore.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.gamescore.dto.ApiResponse;

/**
 * 全域例外處理：把所有錯誤轉成統一的 ApiResponse 格式，code 和 HTTP status 相同
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	/**
	 * 業務邏輯錯誤（Service 主動丟出）
	 */
	@ExceptionHandler(BusinessException.class)
	public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
		return build(e.getStatus(), e.getMessage());
	}

	/**
	 * @RequestBody 參數驗證失敗（@NotBlank、@Size 等），回傳第一個錯誤訊息
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Void>> handleNotValid(MethodArgumentNotValidException e) {
		String message = e.getBindingResult().getFieldErrors().stream()
				.findFirst()
				.map(FieldError::getDefaultMessage)
				.orElse("參數驗證失敗");
		return build(HttpStatus.BAD_REQUEST, message);
	}

	/**
	 * 方法參數驗證失敗
	 */
	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodValidation(HandlerMethodValidationException e) {
		String message = e.getAllErrors().stream()
				.findFirst()
				.map(error -> error.getDefaultMessage())
				.orElse("參數驗證失敗");
		return build(HttpStatus.BAD_REQUEST, message);
	}

	/**
	 * JSON 格式錯誤，或欄位型別不對（例如分數傳入文字）
	 */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException e) {
		log.warn("請求格式錯誤：{}", e.getMessage());
		return build(HttpStatus.BAD_REQUEST, "請求格式錯誤");
	}

	/**
	 * 網址參數型別錯誤（例如 /sessions/abc）
	 */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
		return build(HttpStatus.BAD_REQUEST, "網址參數格式錯誤：" + e.getName());
	}

	/**
	 * HTTP method 不支援（例如對只能 GET 的網址送 POST）
	 */
	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException e) {
		return build(HttpStatus.METHOD_NOT_ALLOWED, "不支援的請求方式：" + e.getMethod());
	}

	/**
	 * 找不到對應的網址
	 */
	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException e) {
		return build(HttpStatus.NOT_FOUND, "找不到這個網址");
	}

	/**
	 * 其他沒有預期到的錯誤：記錄 log，對外只回傳通用訊息
	 */
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleOther(Exception e) {
		log.error("系統發生未預期的錯誤", e);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "系統發生錯誤，請稍後再試");
	}

	// 組出 HTTP status 和 ApiResponse 一致的回應
	private ResponseEntity<ApiResponse<Void>> build(HttpStatus status, String message) {
		return ResponseEntity.status(status).body(ApiResponse.fail(status.value(), message));
	}
}
