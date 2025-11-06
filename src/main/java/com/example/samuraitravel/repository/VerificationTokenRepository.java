// メール認証機能の実装に必要なモデル（リポジトリ）
package com.example.samuraitravel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.VerificationToken;

//Verification_Tokensテーブルの認可用リポジトリ（モデル）<エンティティのクラス型, 主キーのデータ型>
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Integer> {
	
	// findByToken()はトークンに一致するデータをverification_tokensテーブルから探すメソッド
	public VerificationToken findByToken(String token);
}
