package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 所有 API 統一的回傳格式
 *
 * @param code    狀態碼，和 HTTP status 相同（200、400、404、500）
 * @param message 訊息
 * @param data    回傳資料，沒有資料時為 null
 */
@Schema(description = "統一回傳格式")
public record ApiResponse<T>(
		@Schema(description = "狀態碼，和 HTTP status 相同", example = "200") int code,
		@Schema(description = "訊息", example = "成功") String message,
		@Schema(description = "回傳資料") T data) {

	/**
	 * 成功，並回傳資料
	 */
	public static <T> ApiResponse<T> success(T data) {
		return new ApiResponse<>(200, "成功", data);
	}

	/**
	 * 成功，沒有回傳資料
	 */
	public static ApiResponse<Void> success() {
		return new ApiResponse<>(200, "成功", null);
	}

	/**
	 * 失敗
	 */
	public static ApiResponse<Void> fail(int code, String message) {
		return new ApiResponse<>(code, message, null);
	}
}
