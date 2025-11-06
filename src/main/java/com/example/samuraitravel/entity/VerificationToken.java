// メール認証機能の実装に必要なモデル（エンティティ）
package com.example.samuraitravel.entity;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "verification_tokens")
@Data
public class VerificationToken {
	// フィールドの定義
	
	@Id // 主キー
	@GeneratedValue(strategy = GenerationType.IDENTITY) // 主キーのカラムに設定する値を自動生成する
	@Column(name = "id") // フィールドにデータベースのカラムを紐づける
	private Integer id;
	
	@OneToOne // 一対一のエンティティの外部キーに対応するフィールドにつける
	@JoinColumn (name = "user_id")
	private User user;
	
	@Column(name = "token")
	private String token;
	
	// INSERT文, updata文を発行するとき、このカラムを除外する（日時の作成はDBが自動で値を入れるため）
	@Column(name = "created_at", insertable = false, updatable = false)
	private Timestamp createdAt;
	
	@Column(name ="updated_at", insertable = false, updatable = false)
	private Timestamp updatedAt;
}
