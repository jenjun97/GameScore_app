package com.gamescore.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 建立場次的回應
 *
 * @param id 新場次的 id
 */
@Schema(description = "建立場次的回應")
public record CreateSessionResponse(
		@Schema(description = "新場次的 id", example = "3") Long id) {
}
