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
 * 遊戲場次（t_session）
 */
@Entity
@Table(name = "t_session")
@Getter
@Setter
public class Session {

	// 場次ID
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// 場次名稱
	@Column(name = "session_name", nullable = false, length = 50)
	private String sessionName;

	// 是否刪除（軟刪除）
	@Column(name = "is_deleted", nullable = false)
	private boolean deleted = false;

	// 建立時間（新增時自動帶入）
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	// 更新時間（修改時自動更新）
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
