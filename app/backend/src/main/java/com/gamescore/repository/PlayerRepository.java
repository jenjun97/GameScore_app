package com.gamescore.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gamescore.entity.Player;

/**
 * 玩家 Repository
 */
@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

	/**
	 * 查詢場次的所有玩家，依座位順序排序
	 */
	List<Player> findByFkSessionIdOrderBySeatNoAsc(Long fkSessionId);
}
