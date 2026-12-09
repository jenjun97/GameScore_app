package com.gamescore.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 記分表
 *
 * @param id          場次 id
 * @param sessionName 場次名稱
 * @param createdAt   建立時間
 * @param roundCount  目前共幾局
 * @param players     玩家與總分（依座位順序）
 * @param rounds      每一局的分數（依局數排序）
 */
@Schema(description = "記分表")
public record ScoreboardResponse(
		@Schema(description = "場次 id", example = "3") Long id,
		@Schema(description = "場次名稱", example = "小p家，13支") String sessionName,
		@Schema(description = "建立時間", example = "2026-11-10 20:30:00")
		@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt,
		@Schema(description = "目前共幾局", example = "2") int roundCount,
		@Schema(description = "玩家與總分（依座位順序）") List<PlayerTotalResponse> players,
		@Schema(description = "每一局的分數（依局數排序）") List<RoundScoresResponse> rounds) {
}
