package com.gamescore.component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.gamescore.dto.LossItemRequest;
import com.gamescore.entity.Player;
import com.gamescore.exception.BusinessException;

/**
 * 大老二計分規則（新增一局、修改一局共用）
 *
 * <pre>
 * 規則：
 * 1. 剛好一位玩家的輸分留空（null），這位是贏家
 * 2. 其他玩家的輸分必須是正整數
 * 3. 輸家記為 -輸分，贏家拿到所有輸分的總和
 * </pre>
 */
@Component
public class Big2ScoreCalculator {

	/**
	 * 驗證輸分資料是否符合規則
	 *
	 * @param losses  前端送來的輸分
	 * @param players 場次的所有玩家
	 * @throws BusinessException 不符合規則時丟出（400）
	 */
	public void validate(List<LossItemRequest> losses, List<Player> players) {
		// 1. 輸分必須剛好涵蓋場次的每一位玩家
		validatePlayersMatch(losses, players);
		// 2. 贏家必須剛好一位
		validateOneWinner(losses);
		// 3. 輸家的輸分必須是正整數
		validatePositiveLosses(losses);
	}

	/**
	 * 計算每位玩家這一局的分數
	 *
	 * @param losses 已通過 validate 的輸分
	 * @return key：玩家 id，value：分數（贏為正、輸為負）
	 */
	public Map<Long, Integer> calculate(List<LossItemRequest> losses) {
		// 1. 贏家分數 = 所有輸分的總和
		int winnerScore = sumLosses(losses);
		// 2. 輸家記負分、贏家記總和
		return toScoreMap(losses, winnerScore);
	}

	// 驗證輸分的玩家和場次玩家完全一致（不多、不少、不重複）
	private void validatePlayersMatch(List<LossItemRequest> losses, List<Player> players) {
		Set<Long> lossPlayerIds = losses.stream().map(LossItemRequest::playerId).collect(Collectors.toSet());
		Set<Long> sessionPlayerIds = players.stream().map(Player::getId).collect(Collectors.toSet());
		if (losses.size() != players.size() || !lossPlayerIds.equals(sessionPlayerIds)) {
			throw BusinessException.badRequest("輸分資料必須包含這個場次的每一位玩家");
		}
	}

	// 驗證輸分留空（贏家）剛好一位
	private void validateOneWinner(List<LossItemRequest> losses) {
		long winnerCount = losses.stream().filter(item -> item.loss() == null).count();
		if (winnerCount != 1) {
			throw BusinessException.badRequest("贏家（輸分留空）必須剛好一位");
		}
	}

	// 驗證輸家的輸分都是正整數
	private void validatePositiveLosses(List<LossItemRequest> losses) {
		boolean hasInvalid = losses.stream()
				.map(LossItemRequest::loss)
				.filter(Objects::nonNull)
				.anyMatch(loss -> loss < 1);
		if (hasInvalid) {
			throw BusinessException.badRequest("輸分必須大於 0");
		}
	}

	// 加總所有輸分
	private int sumLosses(List<LossItemRequest> losses) {
		return losses.stream()
				.map(LossItemRequest::loss)
				.filter(Objects::nonNull)
				.mapToInt(Integer::intValue)
				.sum();
	}

	// 轉成「玩家 id → 分數」，保留原本順序
	private Map<Long, Integer> toScoreMap(List<LossItemRequest> losses, int winnerScore) {
		Map<Long, Integer> scoreMap = new LinkedHashMap<>();
		for (LossItemRequest item : losses) {
			int score = (item.loss() == null) ? winnerScore : -item.loss();
			scoreMap.put(item.playerId(), score);
		}
		return scoreMap;
	}
}
