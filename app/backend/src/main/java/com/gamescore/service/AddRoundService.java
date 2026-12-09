package com.gamescore.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.component.Big2ScoreCalculator;
import com.gamescore.dto.AddRoundResponse;
import com.gamescore.dto.RoundRequest;
import com.gamescore.entity.Player;
import com.gamescore.entity.Score;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.ScoreRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 新增一局
 */
@Service
public class AddRoundService {

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlayerRepository playerRepository;

	@Autowired
	private ScoreRepository scoreRepository;

	@Autowired
	private Big2ScoreCalculator big2ScoreCalculator;

	/**
	 * 依大老二規則計算分數，新增為場次的下一局
	 *
	 * @param sessionId 場次 id
	 * @param request   每位玩家的輸分（贏家留空）
	 * @return 新增的局數
	 * @throws BusinessException 場次不存在（404）、輸分不合規則（400）
	 */
	@Transactional
	public AddRoundResponse execute(Long sessionId, RoundRequest request) {
		// 1. 鎖住場次，避免同時新增造成局數重複
		lockSession(sessionId);
		// 2. 查詢場次玩家
		List<Player> players = findPlayers(sessionId);
		// 3. 驗證輸分
		big2ScoreCalculator.validate(request.losses(), players);
		// 4. 計算每位玩家的分數
		Map<Long, Integer> scoreMap = big2ScoreCalculator.calculate(request.losses());
		// 5. 取得新的局數
		int roundNo = nextRoundNo(sessionId);
		// 6. 儲存分數
		saveScores(sessionId, roundNo, scoreMap);
		return new AddRoundResponse(roundNo);
	}

	// 鎖住場次（SELECT ... FOR UPDATE），找不到就丟 404
	private void lockSession(Long sessionId) {
		sessionRepository.findByIdForUpdate(sessionId)
				.orElseThrow(() -> BusinessException.notFound("場次不存在"));
	}

	// 查詢場次玩家
	private List<Player> findPlayers(Long sessionId) {
		return playerRepository.findByFkSessionIdOrderBySeatNoAsc(sessionId);
	}

	// 目前最大局數 + 1
	private int nextRoundNo(Long sessionId) {
		return scoreRepository.findMaxRoundNo(sessionId) + 1;
	}

	// 每位玩家寫入一筆分數
	private void saveScores(Long sessionId, int roundNo, Map<Long, Integer> scoreMap) {
		List<Score> scores = scoreMap.entrySet().stream().map(entry -> {
			Score score = new Score();
			score.setFkSessionId(sessionId);
			score.setFkPlayerId(entry.getKey());
			score.setRoundNo(roundNo);
			score.setScore(entry.getValue());
			return score;
		}).toList();
		scoreRepository.saveAll(scores);
	}
}
