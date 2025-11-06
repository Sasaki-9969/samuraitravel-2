// 民宿の予約機能のモデル（リポジトリ）
package com.example.samuraitravel.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.Reservation;
import com.example.samuraitravel.entity.User;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
	// 特定のユーザーに紐づいた予約を新着順に取得するメソッド
	public Page<Reservation> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
	
	// idが最も大きい予約データを取得するメソッド
	public Reservation findFirstByOrderByIdDesc();
}
