// メール認証用のイベントの作成（リスナークラス→イベントクラスからの通知を受けてメソッドの実行をする）認証メールの送信
package com.example.samuraitravel.event;

import java.util.UUID;

import org.springframework.context.event.EventListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.service.VerificationTokenService;

@Component // ListenerクラスのインスタンスがDIコンテナに登録されるようにする
public class SignupEventListener {
	// フィールドを定義
	private final VerificationTokenService verificationTokenService;
	private final JavaMailSender javaMailSender;
	
	// コンストラクタ
	public SignupEventListener(VerificationTokenService verificationTokenService, JavaMailSender mailSender) {
		this.verificationTokenService = verificationTokenService;
		this.javaMailSender = mailSender;  // メールを送るインターフェース
	}
	
	@EventListener // イベント発生時に実行させるメソッド（どのイベント発生時かを指定するため引数にはイベントクラスを設定する）
	private void onSignupEvent(SignupEvent signupEvent) {
		// SignupEventクラスから通知を受けたときに実行される処理
		User user = signupEvent.getUser();
		String token = UUID.randomUUID().toString();  // トークンをUUIDで生成
		verificationTokenService.create(user, token);
		
		String senderAddress = "minihito12@icolud.com";
		String recipientAddress = user.getEmail();
		String subject = "メール認証";
		String confirmationUrl = signupEvent.getRequestUrl() + "/verify?token=" + token;
		String message = "以下のリンクをクリックして会員登録を完了してください。";
		
		// SimpleMailMessageクラスでメールメッセージをオブジェクトとして作成できる
		SimpleMailMessage mailMessage = new SimpleMailMessage();
		mailMessage.setFrom(senderAddress);
        mailMessage.setTo(recipientAddress);
        mailMessage.setSubject(subject);
        mailMessage.setText(message + "\n" + confirmationUrl);
        javaMailSender.send(mailMessage);
    }
}
