package com.gamescore.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * 新增或修改一局的請求
 *
 * @param losses 每位玩家的輸分；贏家的 loss 給 null
 */
@Schema(description = "新增或修改一局的請求")
public record RoundRequest(
		@Schema(description = "每位玩家的輸分，必須包含場次的所有玩家；贏家的 loss 給 null")
		@NotEmpty(message = "輸分資料不可空白")
		List<@Valid @NotNull(message = "輸分資料不可空白") LossItemRequest> losses) {
}
