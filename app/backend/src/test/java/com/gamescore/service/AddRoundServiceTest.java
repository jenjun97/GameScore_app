package com.gamescore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gamescore.component.Big2ScoreCalculator;
import com.gamescore.dto.AddRoundResponse;
import com.gamescore.dto.LossItemRequest;
import com.gamescore.dto.RoundRequest;
import com.gamescore.entity.Player;
import com.gamescore.entity.Score;
import com.gamescore.entity.Session;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.ScoreRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 新增一局 Service 測試（用 Mockito 模擬 Repository，不需要連 DB）
 */
@ExtendWith(MockitoExtension.class)
class AddRoundServiceTest {

	@Mock
	private SessionRepository sessionRepository;

	@Mock
	private PlayerRepository playerRepository;

	@Mock
	private ScoreRepository scoreRepository;

	@Spy
	private Big2ScoreCalculator big2ScoreCalculator;

	@InjectMocks
	private AddRoundService addRoundService;

	private Player player(Long id, int seatNo) {
		Player p = new Player();
		p.setId(id);
		p.setSeatNo(seatNo);
		return p;
	}

	@Test
	@SuppressWarnings("unchecked")
	void 新增為下一局並儲存每位玩家的分數() {
		when(sessionRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(new Session()));
		when(playerRepository.findByFkSessionIdOrderBySeatNoAsc(1L))
				.thenReturn(List.of(player(11L, 1), player(12L, 2)));
		when(scoreRepository.findMaxRoundNo(1L)).thenReturn(2);

		RoundRequest request = new RoundRequest(List.of(
				new LossItemRequest(11L, 7),
				new LossItemRequest(12L, null)));
		AddRoundResponse response = addRoundService.execute(1L, request);

		assertThat(response.roundNo()).isEqualTo(3);
		ArgumentCaptor<List<Score>> captor = ArgumentCaptor.forClass(List.class);
		verify(scoreRepository).saveAll(captor.capture());
		assertThat(captor.getValue())
				.extracting(Score::getFkPlayerId, Score::getRoundNo, Score::getScore)
				.containsExactly(
						org.assertj.core.groups.Tuple.tuple(11L, 3, -7),
						org.assertj.core.groups.Tuple.tuple(12L, 3, 7));
	}

	@Test
	void 場次不存在時回傳404且不寫入() {
		when(sessionRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

		RoundRequest request = new RoundRequest(List.of(new LossItemRequest(11L, null)));

		assertThatThrownBy(() -> addRoundService.execute(99L, request))
				.isInstanceOf(BusinessException.class)
				.hasMessage("場次不存在");
		verify(scoreRepository, never()).saveAll(any());
	}
}
