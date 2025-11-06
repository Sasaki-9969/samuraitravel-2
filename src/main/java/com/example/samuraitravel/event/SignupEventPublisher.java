// メール認証用のイベントの作成（パブリッシャークラス→イベントの発行（発生させる））　コントローラから呼び出す
package com.example.samuraitravel.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.example.samuraitravel.entity.User;

@Component // DIコンテナに登録し呼び出すクラス（コントローラ）に対してDIを行う
public class SignupEventPublisher {
	private final ApplicationEventPublisher applicationEventPublisher; // インターフェース
	
	// コンストラクタインジェクション
	public SignupEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
		this.applicationEventPublisher = applicationEventPublisher;
	}
	
	// イベントを発行するメソッド （SignupEventクラスに発行）　　登録したユーザー情報と、リクエストを受けたURLを渡す
	public void publishSignupEvent(User user, String requestUrl) {
		// SignupEventクラスのインスタンス化して渡す
		applicationEventPublisher.publishEvent(new SignupEvent(this, user, requestUrl));
	}
}
