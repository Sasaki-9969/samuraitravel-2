package com.example.samuraitravel.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.samuraitravel.entity.User;

// ログイン機能　UserDetailsインターフェースを実装したクラス（認証・認可に必要なユーザー名・パスワードなどのユーザー情報を保持する役割）
public class UserDetailsImpl implements UserDetails {
	// ユーザー情報の管理用フィールド
	private final User user; // ユーザーエンティティ
	private final Collection<GrantedAuthority> authorities; // ロール（役割）を保持するGrantedAuthorityインターフェースのリスト
	
	// コンストラクタの定義(初期化)
	public UserDetailsImpl(User user, Collection<GrantedAuthority> authorities) {
		this.user = user;
		this.authorities = authorities;
	}
	
	public User getUser() {
		return user;
	}
	
	// ハッシュ化済みのパスワードを返す
	@Override
	public String getPassword() {
		return user.getPassword();
	}
	
	// ログイン時に利用するユーザー名（メールアドレス）を返す
	@Override
	public String getUsername() {
		return user.getEmail();
	}
	
	// ロールのコレクションを返す
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}
	
	// アカウントが期限切れでなければtrueを返す
	@Override
	public boolean isAccountNonExpired() {
		return true;
	}
	
	// ユーザーがロックされていなければtrueを返す
	@Override
	public boolean isAccountNonLocked() {
		return true;
	}
	
	// ユーザーのパスワードが期限切れでなければtrueを返す
	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}
	
	// ユーザーが有効であればtrueを返す
	@Override
	public boolean isEnabled() {
	    return user.getEnabled();
	}

}



