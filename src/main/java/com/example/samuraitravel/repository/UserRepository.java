package com.example.samuraitravel.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.User;

// Userテーブルの認可用リポジトリ（モデル）<エンティティのクラス型, 主キーのデータ型>
public interface UserRepository extends JpaRepository <User, Integer> {
	public User findByEmail(String email); // メールアドレスでユーザーを検索する
	public Page<User> findByNameLikeOrFuriganaLike(String nameKeyword, String furiganaKeyword, Pageable pageable); // 管理者用の会員ページで氏名またはフリガナでユーザーを検索
}
 