package com.gamescore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.entity.Session;
import com.gamescore.exception.BusinessException;
import com.gamescore.repository.SessionRepository;

/**
 * 刪除場次（軟刪除）
 */
@Service
public class DeleteSessionService {

	@Autowired
	private SessionRepository sessionRepository;

	/**
	 * 把場次標記為已刪除，玩家和分數保留在 DB
	 *
	 * @param sessionId 場次 id
	 * @throws BusinessException 場次不存在（404）
	 */
	@Transactional
	public void execute(Long sessionId) {
		// 1. 查詢場次
		Session session = findSession(sessionId);
		// 2. 標記為已刪除
		markDeleted(session);
	}

	// 查詢未刪除的場次，找不到就丟 404
	private Session findSession(Long sessionId) {
		return sessionRepository.findByIdAndDeletedFalse(sessionId)
				.orElseThrow(() -> BusinessException.notFound("場次不存在"));
	}

	// 標記為已刪除
	private void markDeleted(Session session) {
		session.setDeleted(true);
		sessionRepository.save(session);
	}
}
