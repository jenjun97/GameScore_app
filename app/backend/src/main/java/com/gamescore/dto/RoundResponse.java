package com.gamescore.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 查詢某一局的回應
 *
 * @param roundNo 局數
 * @param scores  每位玩家的分數（依座位順序）
 */
@Schema(description = "查詢某一局的回應")
public record RoundResponse(
		@Schema(description = "局數", example = "1") Integer roundNo,
		@Schema(description = "每位玩家的分數（依座位順序）") List<RoundScoreItemResponse> scores) {
}
