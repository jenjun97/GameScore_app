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
 * 場次玩家（t_player）
 */
@Entity
@Table(name = "t_player")
@Getter
@Setter
public class Player {

	// 玩家ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 所屬場次ID
	@Column(name = "fk_session_id", nullable = false)
	private Long fkSessionId;

	// 座位順序（1～8，決定顯示順序）
	@Column(name = "seat_no", nullable = false)
	private Integer seatNo;

	// 玩家名稱
	@Column(name = "player_name", nullable = false, length = 20)
	private String playerName;

	// 建立時間
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新時間
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
