package com.gamescore.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 記分表中的某一局
 *
 * @param roundNo 局數
 * @param scores  該局每位玩家的分數（依座位順序）
 */
@Schema(description = "記分表中的某一局")
public record RoundScoresResponse(
		@Schema(description = "局數", example = "1") Integer roundNo,
		@Schema(description = "該局每位玩家的分數（依座位順序）") List<ScoreItemResponse> scores) {
}
