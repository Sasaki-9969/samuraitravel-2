package com.example.samuraitravel.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;


// Spring Securityの設定をするクラス セキュリティ機能に関する設定を行う
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// アクセス許可に関する設定
			.authorizeHttpRequests((requests) -> requests
				.requestMatchers("/css/**", "/images/**", "/js/**", "/storage/**", "/", "/signup/**", "/houses", "/houses/{id}", "/stripe/webhook", "/houses/{houseId}/reviews").permitAll() // すべてのユーザーにアクセスを許可するURL
				.requestMatchers("/admin/**").hasRole("ADMIN") // 管理者にのみアクセスを許可するURL
				.anyRequest().authenticated() // 上記以外のURLはログインが必要（会員・管理者）は問わない
			)
			
			// ログインに関する設定
			.formLogin((form) -> form
				.loginPage("/login")             // ログインページのURLを設定する
				.loginProcessingUrl("/login")    // ログインフォームの送信先URL
				.defaultSuccessUrl("/?loggedIn") // ログイン成功時のリダイレクト先URL
				.failureUrl("/login?error")      // ログイン失敗時のリダイレクト先URL
				.permitAll()                     // 認証不要（誰でもアクセスできる）
			)
			
			// ログアウトに関する設定
			.logout((logout) -> logout
				.logoutSuccessUrl("/?loggedOut") //ログアウト時のリダイレクト先URL
				.permitAll()                     // 認証不要（誰でもアクセスできる）
			)
			
			// CSRF設定
			.csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/stripe/webhook")));
		
		return http.build();
	}
	
	// パスワードのハッシュアルゴリズム（BCｒｙｐｔ）を設定する
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
		
}
