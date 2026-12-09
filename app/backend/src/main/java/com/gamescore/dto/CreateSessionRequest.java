package com.gamescore.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 建立場次的請求
 *
 * @param sessionName 場次名稱
 * @param playerNames 玩家名稱（依座位順序）
 */
@Schema(description = "建立場次的請求")
public record CreateSessionRequest(
		@Schema(description = "場次名稱（遊戲名稱或地點）", example = "小p家，13支")
		@NotBlank(message = "場次名稱不可空白")
		@Size(max = 50, message = "場次名稱最多 50 個字")
		String sessionName,

		@Schema(description = "玩家名稱，2～8 位，依座位順序", example = "[\"阿明\", \"小華\", \"大雄\", \"胖虎\"]")
		@NotNull(message = "玩家名稱不可空白")
		@Size(min = 2, max = 8, message = "玩家人數必須是 2～8 位")
		List<@NotBlank(message = "玩家名稱不可空白") @Size(max = 20, message = "玩家名稱最多 20 個字") String> playerNames) {
}
