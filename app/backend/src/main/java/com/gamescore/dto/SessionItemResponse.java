package com.gamescore.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 場次列表的單筆資料
 *
 * @param id          場次 id
 * @param sessionName 場次名稱
 * @param createdAt   建立時間
 */
@Schema(description = "場次列表的單筆資料")
public record SessionItemResponse(
		@Schema(description = "場次 id", example = "3") Long id,
		@Schema(description = "場次名稱", example = "小p家，13支") String sessionName,
		@Schema(description = "建立時間", example = "2026-11-10 20:30:00")
		@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt) {
}
