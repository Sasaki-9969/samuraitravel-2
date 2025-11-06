// メール認証用のイベントの作成（イベントクラス→リスナークラスにイベント発生の通知する）
package com.example.samuraitravel.event;

import org.springframework.context.ApplicationEvent;

import com.example.samuraitravel.entity.User;

import lombok.Getter;

@Getter
// ApplicationEventクラスの継承（イベント作成・保持するクラス）
public class SignupEvent extends ApplicationEvent {
	private User user;          // 登録されたユーザー情報
	private String requestUrl;  // リクエストを受けたURL
	
	// コンストラクタ（イベントに必要な情報を渡す）
	public SignupEvent(Object source,User user, String requestUrl) {
		super(source); //ApplicationEvent（親クラス）のコンストラクタを呼び出す
		
		this.user = user;              // イベントにユーザー情報を持たせる
		this.requestUrl = requestUrl;  // イベントに知クエスト情報を持たせる
	}
}
