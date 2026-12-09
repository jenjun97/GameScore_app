package com.gamescore.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

/**
 * 業務邏輯錯誤（例如場次不存在、輸分不合規則）。
 * 由 GlobalExceptionHandler 統一轉成 ApiResponse 回傳。
 */
@Getter
public class BusinessException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	// 要回傳的 HTTP status
	private final HttpStatus status;

	public BusinessException(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	/**
	 * 400：請求內容不合規則
	 */
	public static BusinessException badRequest(String message) {
		return new BusinessException(HttpStatus.BAD_REQUEST, message);
	}

	/**
	 * 404：資料不存在
	 */
	public static BusinessException notFound(String message) {
		return new BusinessException(HttpStatus.NOT_FOUND, message);
	}
}
