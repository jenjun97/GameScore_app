package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 某位玩家這一局的輸分
 *
 * @param playerId 玩家 id
 * @param loss     輸分（正整數）；贏家給 null
 */
@Schema(description = "某位玩家這一局的輸分")
public record LossItemRequest(
		@Schema(description = "玩家 id", example = "12")
		@NotNull(message = "玩家 id 不可空白")
		Long playerId,

		@Schema(description = "輸分（正整數）；贏家給 null", example = "12", nullable = true)
		@Min(value = 1, message = "輸分必須大於 0")
		@Max(value = 100000, message = "輸分不可超過 100000")
		Integer loss) {
}
