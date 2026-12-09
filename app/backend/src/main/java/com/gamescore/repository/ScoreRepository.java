package com.gamescore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gamescore.entity.Score;

/**
 * 分數 Repository
 */
@Repository
public interface ScoreRepository extends JpaRepository<Score, Long> {

	/**
	 * 查詢場次的所有分數，依局數排序
	 */
	List<Score> findByFkSessionIdOrderByRoundNoAsc(Long fkSessionId);

	/**
	 * 查詢場次某一局的分數
	 */
	List<Score> findByFkSessionIdAndRoundNo(Long fkSessionId, Integer roundNo);

	/**
	 * 查詢場次目前最大的局數，沒有任何一局時回傳 0
	 */
	@Query("SELECT COALESCE(MAX(s.roundNo), 0) FROM Score s WHERE s.fkSessionId = :sessionId")
	int findMaxRoundNo(@Param("sessionId") Long sessionId);
}
