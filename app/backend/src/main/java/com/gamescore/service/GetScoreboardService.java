package com.gamescore.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.dto.PlayerTotalResponse;
import com.gamescore.dto.RoundScoresResponse;
import com.gamescore.dto.ScoreItemResponse;
import com.gamescore.dto.ScoreboardResponse;
import com.gamescore.entity.Player;
import com.gamescore.entity.Score;
import com.gamescore.entity.Session;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.ScoreRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 查詢記分表
 */
@Service
public class GetScoreboardService {

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlayerRepository playerRepository;

	@Autowired
	private ScoreRepository scoreRepository;

	/**
	 * 查詢場次的記分表：玩家總分，以及每一局的分數
	 *
	 * @param sessionId 場次 id
	 * @return 記分表
	 * @throws BusinessException 場次不存在（404）
	 */
	@Transactional(readOnly = true)
	public ScoreboardResponse execute(Long sessionId) {
		// 1. 查詢場次
		Session session = findSession(sessionId);
		// 2. 查詢玩家（依座位順序）
		List<Player> players = findPlayers(sessionId);
		// 3. 查詢所有分數
		List<Score> scores = findScores(sessionId);
		// 4. 計算每位玩家總分
		List<PlayerTotalResponse> playerTotals = buildPlayerTotals(players, scores);
		// 5. 依局數整理每一局的分數
		List<RoundScoresResponse> rounds = buildRounds(players, scores);
		// 6. 組成記分表
		return new ScoreboardResponse(session.getId(), session.getSessionName(), session.getCreatedAt(),
				rounds.size(), playerTotals, rounds);
	}

	// 查詢未刪除的場次，找不到就丟 404
	private Session findSession(Long sessionId) {
		return sessionRepository.findByIdAndDeletedFalse(sessionId)
				.orElseThrow(() -> BusinessException.notFound("場次不存在"));
	}

	// 查詢場次玩家
	private List<Player> findPlayers(Long sessionId) {
		return playerRepository.findByFkSessionIdOrderBySeatNoAsc(sessionId);
	}

	// 查詢場次所有分數
	private List<Score> findScores(Long sessionId) {
		return scoreRepository.findByFkSessionIdOrderByRoundNoAsc(sessionId);
	}

	// 計算每位玩家的總分（還沒有任何一局時為 0）
	private List<PlayerTotalResponse> buildPlayerTotals(List<Player> players, List<Score> scores) {
		Map<Long, Integer> totalMap = scores.stream()
				.collect(Collectors.groupingBy(Score::getFkPlayerId, Collectors.summingInt(Score::getScore)));
		return players.stream()
				.map(p -> new PlayerTotalResponse(p.getId(), p.getSeatNo(), p.getPlayerName(),
						totalMap.getOrDefault(p.getId(), 0)))
				.toList();
	}

	// 依局數分組，每一局內的分數依座位順序排列
	private List<RoundScoresResponse> buildRounds(List<Player> players, List<Score> scores) {
		Map<Integer, List<Score>> roundMap = scores.stream()
				.collect(Collectors.groupingBy(Score::getRoundNo, TreeMap::new, Collectors.toList()));
		return roundMap.entrySet().stream()
				.map(entry -> new RoundScoresResponse(entry.getKey(), toScoreItems(players, entry.getValue())))
				.toList();
	}

	// 某一局的分數，依座位順序轉成回應格式
	private List<ScoreItemResponse> toScoreItems(List<Player> players, List<Score> roundScores) {
		Map<Long, Integer> scoreMap = roundScores.stream()
				.collect(Collectors.toMap(Score::getFkPlayerId, Score::getScore));
		return players.stream()
				.map(p -> new ScoreItemResponse(p.getId(), scoreMap.getOrDefault(p.getId(), 0)))
				.toList();
	}
}
