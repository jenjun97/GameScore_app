package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 某位玩家在某一局的分數
 *
 * @param playerId 玩家 id
 * @param score    分數（贏為正、輸為負）
 */
@Schema(description = "某位玩家在某一局的分數")
public record ScoreItemResponse(
		@Schema(description = "玩家 id", example = "11") Long playerId,
		@Schema(description = "分數（贏為正、輸為負）", example = "20") Integer score) {
}
