package com.gamescore.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gamescore.dto.SessionItemResponse;
import com.gamescore.entity.Session;
import com.gamescore.repository.SessionRepository;

/**
 * 查詢場次列表
 */
@Service
public class ListSessionService {

	@Autowired
	private SessionRepository sessionRepository;

	/**
	 * 查詢所有未刪除的場次，新的在前
	 *
	 * @return 場次列表
	 */
	@Transactional(readOnly = true)
	public List<SessionItemResponse> execute() {
		// 1. 查詢未刪除的場次
		List<Session> sessions = findSessions();
		// 2. 轉成回應格式
		return toResponse(sessions);
	}

	// 查詢未刪除的場次
	private List<Session> findSessions() {
		return sessionRepository.findByDeletedFalseOrderByIdDesc();
	}

	// Entity 轉成回應格式
	private List<SessionItemResponse> toResponse(List<Session> sessions) {
		return sessions.stream()
				.map(s -> new SessionItemResponse(s.getId(), s.getSessionName(), s.getCreatedAt()))
				.toList();
	}
}
