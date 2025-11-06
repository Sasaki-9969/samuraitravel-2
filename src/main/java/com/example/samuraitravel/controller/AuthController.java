package com.example.samuraitravel.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.entity.VerificationToken;
import com.example.samuraitravel.event.SignupEventPublisher;
import com.example.samuraitravel.form.SignupForm;
import com.example.samuraitravel.service.UserService;
import com.example.samuraitravel.service.VerificationTokenService;

//認証用（ログイン・会員登録用）のコントローラ
@Controller
public class AuthController {
	// フィールドの宣言
	private final UserService userService;                           // 会員登録機能を作る。サービスクラス（モデル）
	private final SignupEventPublisher signupEventPublisher;         // メール認証用のイベントクラス
	private final VerificationTokenService verificationTokenService; // メール認証機能の実装に必要なモデル（サービス）ビジネスロジック（トークンの作成・検索）
	
	// コンストラクタインジェクション
	public AuthController(UserService userService, SignupEventPublisher signupEventPublisher, VerificationTokenService verificationTokenService) {
		this.userService = userService;
		this.signupEventPublisher = signupEventPublisher;
		this.verificationTokenService = verificationTokenService;
	}
	
	@GetMapping("/login")
	public String login() {
		return "auth/login"; // ログイン画面のビューを表示(login.html)
	}
	
	// 会員登録ページ用のメソッド
	@GetMapping("/signup")
	public String signup(Model model) {   // ビューにフォームクラスのインスタンスを渡す（Modelインターフェースが自動でインスタンス化）
		model.addAttribute("signupForm", new SignupForm()); // ビューに渡すデータを登録（signupFormがビューに渡すフォーム用のオブジェクト）
		return "auth/signup"; // 会員登録画面のビューを表示（SignupForm.html）
	}
	
	// 会員登録フォームの送信先のメソッド
	@PostMapping("/signup")
	// フォームクラスのインスタンス化（コントローラに引数として書いておくと自動的にインスタンス化される）
	public String signup(@ModelAttribute @Validated SignupForm signupForm,  // @ModelAttributeフォームクラスのインスタンスを割り当てる（バインド）、 @Validated引数に対してバリデーションを行う
						BindingResult bindingResult,						// 引数（フォームクラスのインスタンス）に対してバリデーションを行った結果を保持するインターフェース
						RedirectAttributes redirectAttributes,				// リダイレクト先にデータを渡すためのインターフェース
						HttpServletRequest httpServletRequest,				// HTTPリクエストに関する情報を提供するインターフェース　動的にURLを取得する
						Model model)
	{
		// メールアドレスが登録済みであれば、BindingResultオブジェクトにエラー内容を追加する
		if (userService.isEmailRegistered(signupForm.getEmail())) {
			// インスタンス化して引数をFieldErrorクラスのコンストラクタに渡す
			FieldError fieldError = new FieldError(bindingResult.getObjectName(), "email", "すでに登録済みのメールアドレスです。");
			bindingResult.addError(fieldError); // addErrorメソッドにエラー内容を渡し、独自のエラー内容を追加する
		}
		
		// パスワードとパスワード（確認用）の入力値が一致しなければ、BindingResultオブジェクトにエラー内容を追加する
		if (!userService.isSamePassword(signupForm.getPassword(), signupForm.getPasswordConfirmation())) {
			FieldError fieldError = new FieldError(bindingResult.getObjectName(), "password", "パスワードが一致しません。");
			bindingResult.addError(fieldError);
		}
		
		// .hasErrors()で、エラーが存在するかどうかをチェックする。エラーが存在する場合は会員登録ページを表示。
		if (bindingResult.hasErrors()) {
			model.addAttribute("signupForm", signupForm);
			
			return "auth/signup"; // エラーが存在する場合は会員登録ページを表示。
		}
		
		// 会員登録を行うメソッド（エラーが存在しない場合）
		User createdUser = userService.createUser(signupForm);              // フォームから送信されたデータで、新しいユーザーを作成しDBに保存する
		String requestUrl = new String(httpServletRequest.getRequestURL()); // リクエストを受けたURLを取得し、文字列に変換
		signupEventPublisher.publishSignupEvent(createdUser, requestUrl);   // イベントを発行し、リスナーに通知
		redirectAttributes.addFlashAttribute("successMessage", "ご入力いただいたメールアドレスに認証メールを送信しました。メールに記載されているリンクをクリックし、会員登録を完了してください。"); // リダイレクト先にデータを渡すインターフェース
		
		return "redirect:/"; // トップページにリダイレクト
		
	}
	
	@GetMapping("/signup/verify") // メール認証用のURL
	public String verify(@RequestParam(name = "token") String token, Model model) {
		// リクエストで受け取ったトークンを使って、データベース対応するデータ（VerificationToken）を検索し、その結果がverificationToken変数に入る
		VerificationToken verificationToken = verificationTokenService.getVerificationToken(token);
		
		// メール認証成功時
		if (verificationToken != null) {
			User user = verificationToken.getUser();
			userService.enableUser(user);  // ユーザーを有効化
			String successMessage = "会員登録が完了しました。";
			model.addAttribute("successMessage", successMessage); // ビューに渡すデータを登録するメソッド
		} else {  // メール認証失敗時
			String errorMessage = "トークンが無効です。";
			model.addAttribute("errorMessage", errorMessage); // ビューに渡すデータを登録するメソッド
		}
		
		return "auth/verify";  // ビューを表示（verify.html）
	}
}
