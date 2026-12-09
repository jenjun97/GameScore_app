package com.gamescore.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.dto.RoundResponse;
import com.gamescore.dto.RoundScoreItemResponse;
import com.gamescore.entity.Player;
import com.gamescore.entity.Score;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.ScoreRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 查詢某一局
 */
@Service
public class GetRoundService {

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlayerRepository playerRepository;

	@Autowired
	private ScoreRepository scoreRepository;

	/**
	 * 查詢場次某一局每位玩家的分數（修改分數頁用來顯示原分數）
	 *
	 * @param sessionId 場次 id
	 * @param roundNo   局數
	 * @return 該局每位玩家的分數
	 * @throws BusinessException 場次或該局不存在（404）
	 */
	@Transactional(readOnly = true)
	public RoundResponse execute(Long sessionId, Integer roundNo) {
		// 1. 確認場次存在
		checkSessionExists(sessionId);
		// 2. 查詢場次玩家
		List<Player> players = findPlayers(sessionId);
		// 3. 查詢該局分數
		List<Score> roundScores = findRoundScores(sessionId, roundNo);
		// 4. 依座位順序組成回應
		return new RoundResponse(roundNo, toScoreItems(players, roundScores));
	}

	// 確認場次存在且未刪除，否則丟 404
	private void checkSessionExists(Long sessionId) {
		sessionRepository.findByIdAndDeletedFalse(sessionId)
				.orElseThrow(() -> BusinessException.notFound("場次不存在"));
	}

	// 查詢場次玩家
	private List<Player> findPlayers(Long sessionId) {
		return playerRepository.findByFkSessionIdOrderBySeatNoAsc(sessionId);
	}

	// 查詢該局分數，沒有資料就丟 404
	private List<Score> findRoundScores(Long sessionId, Integer roundNo) {
		List<Score> roundScores = scoreRepository.findByFkSessionIdAndRoundNo(sessionId, roundNo);
		if (roundScores.isEmpty()) {
			throw BusinessException.notFound("第 " + roundNo + " 局不存在");
		}
		return roundScores;
	}

	// 依座位順序轉成回應格式
	private List<RoundScoreItemResponse> toScoreItems(List<Player> players, List<Score> roundScores) {
		Map<Long, Integer> scoreMap = roundScores.stream()
				.collect(Collectors.toMap(Score::getFkPlayerId, Score::getScore));
		return players.stream()
				.map(p -> new RoundScoreItemResponse(p.getId(), p.getPlayerName(), scoreMap.getOrDefault(p.getId(), 0)))
				.toList();
	}
}
