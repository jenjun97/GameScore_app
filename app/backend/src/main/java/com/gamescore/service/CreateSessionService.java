package com.gamescore.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.dto.CreateSessionRequest;
import com.gamescore.dto.CreateSessionResponse;
import com.gamescore.entity.Player;
import com.gamescore.entity.Session;
import com.gamescore.repository.PlayerRepository;
import com.gamescore.repository.SessionRepository;

/**
 * 建立場次及玩家
 */
@Service
public class CreateSessionService {

	@Autowired
	private SessionRepository sessionRepository;

	@Autowired
	private PlayerRepository playerRepository;

	/**
	 * 建立場次，並依順序建立玩家（座位 1～N）
	 *
	 * @param request 場次名稱與玩家名稱
	 * @return 新場次的 id
	 */
	@Transactional
	public CreateSessionResponse execute(CreateSessionRequest request) {
		// 1. 建立場次
		Session session = saveSession(request.sessionName());
		// 2. 建立玩家
		savePlayers(session.getId(), request.playerNames());
		// 3. 回傳新場次 id
		return new CreateSessionResponse(session.getId());
	}

	// 儲存場次
	private Session saveSession(String sessionName) {
		Session session = new Session();
		session.setSessionName(sessionName.trim());
		return sessionRepository.save(session);
	}

	// 依順序儲存玩家，座位從 1 開始
	private void savePlayers(Long sessionId, List<String> playerNames) {
		List<Player> players = new ArrayList<>();
		for (int i = 0; i < playerNames.size(); i++) {
			Player player = new Player();
			player.setFkSessionId(sessionId);
			player.setSeatNo(i + 1);
			player.setPlayerName(playerNames.get(i).trim());
			players.add(player);
		}
		playerRepository.saveAll(players);
	}
}
