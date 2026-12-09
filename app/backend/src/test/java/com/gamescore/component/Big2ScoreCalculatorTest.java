package com.gamescore.component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.gamescore.dto.LossItemRequest;
import com.gamescore.entity.Player;
import com.gamescore.exception.BusinessException;

/**
 * 大老二計分規則測試
 */
class Big2ScoreCalculatorTest {

	private final Big2ScoreCalculator calculator = new Big2ScoreCalculator();

	// 建立測試用玩家 11、12、13
	private List<Player> players() {
		return List.of(player(11L), player(12L), player(13L));
	}

	private Player player(Long id) {
		Player p = new Player();
		p.setId(id);
		return p;
	}

	@Test
	void 贏家拿到所有輸分總和_輸家記負分() {
		List<LossItemRequest> losses = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, 12),
				new LossItemRequest(13L, 8));

		calculator.validate(losses, players());
		Map<Long, Integer> result = calculator.calculate(losses);

		assertThat(result).containsExactly(
				Map.entry(11L, 20),
				Map.entry(12L, -12),
				Map.entry(13L, -8));
		assertThat(result.values().stream().mapToInt(Integer::intValue).sum()).isZero();
	}

	@Test
	void 沒有贏家時拒絕() {
		List<LossItemRequest> losses = List.of(
				new LossItemRequest(11L, 5),
				new LossItemRequest(12L, 12),
				new LossItemRequest(13L, 8));

		assertThatThrownBy(() -> calculator.validate(losses, players()))
				.isInstanceOf(BusinessException.class)
				.hasMessage("贏家（輸分留空）必須剛好一位");
	}

	@Test
	void 兩位贏家時拒絕() {
		List<LossItemRequest> losses = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, null),
				new LossItemRequest(13L, 8));

		assertThatThrownBy(() -> calculator.validate(losses, players()))
				.isInstanceOf(BusinessException.class)
				.hasMessage("贏家（輸分留空）必須剛好一位");
	}

	@Test
	void 輸分為零時拒絕() {
		List<LossItemRequest> losses = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, 0),
				new LossItemRequest(13L, 8));

		assertThatThrownBy(() -> calculator.validate(losses, players()))
				.isInstanceOf(BusinessException.class)
				.hasMessage("輸分必須大於 0");
	}

	@Test
	void 少一位玩家時拒絕() {
		List<LossItemRequest> losses = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, 12));

		assertThatThrownBy(() -> calculator.validate(losses, players()))
				.isInstanceOf(BusinessException.class)
				.hasMessage("輸分資料必須包含這個場次的每一位玩家");
	}

	@Test
	void 玩家重複或不屬於場次時拒絕() {
		List<LossItemRequest> duplicated = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, 12),
				new LossItemRequest(12L, 8));
		List<LossItemRequest> otherSession = List.of(
				new LossItemRequest(11L, null),
				new LossItemRequest(12L, 12),
				new LossItemRequest(99L, 8));

		assertThatThrownBy(() -> calculator.validate(duplicated, players()))
				.isInstanceOf(BusinessException.class);
		assertThatThrownBy(() -> calculator.validate(otherSession, players()))
				.isInstanceOf(BusinessException.class);
	}
}
