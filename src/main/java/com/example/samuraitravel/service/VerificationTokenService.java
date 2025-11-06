//  メール認証機能の実装に必要なモデル（サービス）
package com.example.samuraitravel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.entity.VerificationToken;
import com.example.samuraitravel.repository.VerificationTokenRepository;

@Service // ビジネスロジック（トークンの作成・検索）
public class VerificationTokenService {
	// フィールドの宣言　DBにアクセスするためのリポジトリ
	private final VerificationTokenRepository verificationTokenRepository;
	
	// コンストラクタインジェクション（リポジトリを利用）
	public VerificationTokenService(VerificationTokenRepository verificationTokenRepository) {
		this.verificationTokenRepository = verificationTokenRepository;
	}
	
	@Transactional // トークン作成のメソッド
	public void create(User user, String token) {
		// エンティティ（VerificationTokenクラス）のインスタンス化
		VerificationToken verificationToken = new VerificationToken();
		
		// VerificationTokenのuserフィールドに、引数で受け取ったUserオブジェクトをセッターを使って値をセットする
		verificationToken.setUser(user);
		verificationToken.setToken(token);
		
		verificationTokenRepository.save(verificationToken); // 新しいverificationToken（エンティティ）を作成し保存
	}
	
	// トークンの文字列で検索した結果を返す　トークンに一致するデータをverification_tokensテーブルから探す
	public VerificationToken getVerificationToken(String token) {
		return verificationTokenRepository.findByToken(token);
	}
}