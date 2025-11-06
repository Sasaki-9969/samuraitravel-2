package com.example.samuraitravel.security;

import java.util.ArrayList;
import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.repository.UserRepository;

// 認証・認可のビジネスロジックを担当する UserRepositoryインターフェースのfindByEmail()メソッドを使い、指定したメールアドレスに一致するユーザーを取得
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	// コンストラクタインジェクション（クラスがUserRepositoryに依存している）
	private final UserRepository userRepository;
	
	public UserDetailsServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	@Override // メソッドの定義
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		try {
			User user =  userRepository.findByEmail(email);                  // メールアドレスに対応するUserを検索
			String userRoleName = user.getRole().getName();                  // 取得したユーザーにどんな権限があるか取り出す
			Collection<GrantedAuthority> authorities = new ArrayList<>();    // ロールのリスト用オブジェクトを生成
			authorities.add(new SimpleGrantedAuthority(userRoleName));       // ユーザーのロール名をリストに追加
			return new UserDetailsImpl(user, authorities);                   // インスタンスを生成
		}	catch (Exception e) {
				throw new UsernameNotFoundException("ユーザーが見つかりませんでした。");
		}

	}
}
