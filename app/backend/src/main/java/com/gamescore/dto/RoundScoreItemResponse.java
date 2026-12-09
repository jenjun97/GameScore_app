package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 某一局中某位玩家的分數（含名稱）
 *
 * @param playerId   玩家 id
 * @param playerName 玩家名稱
 * @param score      分數（贏為正、輸為負）
 */
@Schema(description = "某一局中某位玩家的分數")
public record RoundScoreItemResponse(
		@Schema(description = "玩家 id", example = "11") Long playerId,
		@Schema(description = "玩家名稱", example = "阿明") String playerName,
		@Schema(description = "分數（贏為正、輸為負）", example = "20") Integer score) {
}
