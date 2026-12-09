package com.gamescore.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.gamescore.entity.Session;

import jakarta.persistence.LockModeType;

/**
 * 場次 Repository
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

	/**
	 * 查詢所有未刪除的場次，新的在前
	 */
	List<Session> findByDeletedFalseOrderByIdDesc();

	/**
	 * 用 id 查詢未刪除的場次
	 */
	Optional<Session> findByIdAndDeletedFalse(Long id);

	/**
	 * 用 id 查詢未刪除的場次，並鎖住該列（SELECT ... FOR UPDATE）。
	 * 新增或修改一局時使用，避免兩個人同時送出造成局數重複。
	 */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT s FROM Session s WHERE s.id = :id AND s.deleted = false")
	Optional<Session> findByIdForUpdate(@Param("id") Long id);
}
