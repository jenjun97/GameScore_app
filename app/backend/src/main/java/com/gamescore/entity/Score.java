package com.gamescore.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/**
 * 每局分數（t_score），每局每位玩家一筆
 */
@Entity
@Table(name = "t_score")
@Getter
@Setter
public class Score {

	// 分數ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 所屬場次ID
	@Column(name = "fk_session_id", nullable = false)
	private Long fkSessionId;

	// 玩家ID
	@Column(name = "fk_player_id", nullable = false)
	private Long fkPlayerId;

	// 局數（從 1 開始）
	@Column(name = "round_no", nullable = false)
	private Integer roundNo;

	// 分數（贏為正、輸為負）
	@Column(name = "score", nullable = false)
	private Integer score;

	// 建立時間
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新時間
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
