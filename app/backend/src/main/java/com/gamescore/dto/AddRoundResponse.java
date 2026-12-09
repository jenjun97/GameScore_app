package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 新增一局的回應
 *
 * @param roundNo 新增的局數
 */
@Schema(description = "新增一局的回應")
public record AddRoundResponse(
		@Schema(description = "新增的局數", example = "3") Integer roundNo) {
}
