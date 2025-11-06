// 会員登録機能を作る。サービスクラス（モデル）固有の処理やルールを実装するビジネスロジックを担当するクラス
package com.example.samuraitravel.service;


import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.samuraitravel.controller.AdminHouseController;
import com.example.samuraitravel.entity.Role;
import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.form.SignupForm;
import com.example.samuraitravel.form.UserEditForm;
import com.example.samuraitravel.repository.RoleRepository;
import com.example.samuraitravel.repository.UserRepository;

@Service
public class UserService {
	// フィールドの宣言
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	
	// コンストラクタインジェクション（リポジトリを利用）
	public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder, AdminHouseController adminHouseController) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	// フォームから送信された会員情報をデータベースに登録するメソッド	
	@Transactional // 複数のデータベース操作をひとまとめに手続きするためのトランザクション化するアノテーション
	public User createUser(SignupForm signupForm) { // 引数はフォームクラス（SignupForm）
		// エンティティ(Userクラス）をインスタンス化 新規user
		User user = new User();
		// エンティティ（Roleクラス）を取得。（会員登録した人にROLE_GENERALの権限をつける）準備。
		Role role = roleRepository.findByName("ROLE_GENERAL");
		
		// フォーム（signupFormクラス）の値を取得し、セッターを使ってインスタンス化したエンティティの各フィールドにセット
		user.setName(signupForm.getName());
		user.setFurigana(signupForm.getFurigana());
		user.setPostalCode(signupForm.getPostalCode());
		user.setAddress(signupForm.getAddress());
		user.setPhoneNumber(signupForm.getPhoneNumber());
		user.setEmail(signupForm.getEmail());
		user.setPassword(passwordEncoder.encode(signupForm.getPassword())); // パスワードのハッシュ化
		user.setRole(role);
		user.setEnabled(false); // メール認証済みかを判定する（falseで認証済みでない状態でDBに保存。）
		
		return userRepository.save(user); // save（)メソッドでエンティティをデータベースに保存（INSERT）
	}
	

	// フォームから送信された内容でusersテーブルのデータを更新するメソッド（会員更新機能）
	public void updateUser(UserEditForm userEditForm, User user) {
		user.setName(userEditForm.getName());
		user.setFurigana(userEditForm.getFurigana());
		user.setPostalCode(userEditForm.getPostalCode());
		user.setAddress(userEditForm.getAddress());
		user.setPhoneNumber(userEditForm.getPhoneNumber());
		user.setEmail(userEditForm.getEmail());
		
		userRepository.save(user);
	}
	
	// メールアドレスが登録済みかどうかをチェックするメソッド
	public boolean isEmailRegistered(String email) {
		User user = userRepository.findByEmail(email); // メールアドレスでユーザーを検索する
		return user != null; // メールアドレスが登録済ならture（変数userにはUserクラスのオブジェクトが代入される）
	}
	
	// パスワードとパスワード（確認用）の入力値が一致するかどうかをチェックするメソッド
	public boolean isSamePassword(String password, String passwordConfirmation) {
		return password.equals(passwordConfirmation); //equals()メソッドで文字同士を比較（一致すればtureを返す）
	}
	
	// ユーザーを有効にする（SignupEventListenerで認証メールを送信してリンクをクリックするとenableUserが呼ばれる）
	@Transactional
	public void enableUser(User user) { // 既存user
		user.setEnabled(true);         // 一致するデータが見つかれば、そのデータに紐づいたユーザーのenableカラムの値をtureにする
		userRepository.save(user);     // save()メソッドで既存ユーザー情報を保存（UPDATE）
	}
	
	// メールアドレスが変更されたかをチェックする
	public boolean isEmailChanged(UserEditForm userEditForm, User user) {
		return !userEditForm.getEmail().equals(user.getEmail());  // フォームで入力されたメールアドレスが現在のメールアドレスと異なる場合にtrueを返す
	}
	
	// 指定したメールアドレスを持つユーザーを取得する
	public User findUserByEmail(String email) {
		return userRepository.findByEmail(email);
	}
	
	 // すべてのユーザーをページングされた状態で取得する
	public Page<User> findAllUsers(Pageable pageable) {
		return userRepository.findAll(pageable);
	}
	
	// 指定されたキーワードを氏名またはフリガナに含むユーザーを、ページングされた状態で取得する
	public Page<User> findUsersByNameLikeOrFuriganaLike(String nameKeyword, String furiganaKeyword, Pageable pageable) {
		return userRepository.findByNameLikeOrFuriganaLike("%" + nameKeyword + "%", "%" + furiganaKeyword + "%", pageable);
	}
	
	// 指定したidを持つユーザーを取得する（管理者用の会員詳細ページ）
	public Optional<User> findUserById(Integer id) {
		return userRepository.findById(id);
	}

}
