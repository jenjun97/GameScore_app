package com.gamescore.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.component.Big2ScoreCalculator;
import com.gamescore.dto.RoundRequest;
import com.gamescore.entity.Player;
import com.gamescore.entity.Score;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.ScoreRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 修改某一局
 */
@Service
public class UpdateRoundService {

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlayerRepository playerRepository;

	@Autowired
	private ScoreRepository scoreRepository;

	@Autowired
	private Big2ScoreCalculator big2ScoreCalculator;

	/**
	 * 依大老二規則重新計算並覆蓋某一局的分數
	 *
	 * @param sessionId 場次 id
	 * @param roundNo   局數
	 * @param request   每位玩家的新輸分（贏家留空）
	 * @throws BusinessException 場次或該局不存在（404）、輸分不合規則（400）
	 */
	@Transactional
	public void execute(Long sessionId, Integer roundNo, RoundRequest request) {
		// 1. 鎖住場次，避免同時修改
		lockSession(sessionId);
		// 2. 查詢場次玩家
		List<Player> players = findPlayers(sessionId);
		// 3. 驗證輸分
		big2ScoreCalculator.validate(request.losses(), players);
		// 4. 查詢該局原本的分數
		List<Score> roundScores = findRoundScores(sessionId, roundNo);
		// 5. 計算每位玩家的新分數
		Map<Long, Integer> scoreMap = big2ScoreCalculator.calculate(request.losses());
		// 6. 覆蓋並儲存
		updateScores(roundScores, scoreMap);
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

	// 查詢該局分數，沒有資料就丟 404
	private List<Score> findRoundScores(Long sessionId, Integer roundNo) {
		List<Score> roundScores = scoreRepository.findByFkSessionIdAndRoundNo(sessionId, roundNo);
		if (roundScores.isEmpty()) {
			throw BusinessException.notFound("第 " + roundNo + " 局不存在");
		}
		return roundScores;
	}

	// 用新分數覆蓋原本的分數
	private void updateScores(List<Score> roundScores, Map<Long, Integer> scoreMap) {
		for (Score score : roundScores) {
			score.setScore(scoreMap.get(score.getFkPlayerId()));
		}
		scoreRepository.saveAll(roundScores);
	}
}
