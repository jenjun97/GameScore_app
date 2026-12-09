package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 記分表中的玩家與總分
 *
 * @param id         玩家 id
 * @param seatNo     座位順序
 * @param playerName 玩家名稱
 * @param totalScore 總分
 */
@Schema(description = "玩家與總分")
public record PlayerTotalResponse(
		@Schema(description = "玩家 id", example = "11") Long id,
		@Schema(description = "座位順序", example = "1") Integer seatNo,
		@Schema(description = "玩家名稱", example = "阿明") String playerName,
		@Schema(description = "總分", example = "15") int totalScore) {
}
