// 管理者用の会員一覧ページの表示
package com.example.samuraitravel.controller;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.User;
import com.example.samuraitravel.service.UserService;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
	//　フィールドの宣言
	private final UserService userService;
	
	// コンストラクタインジェクション
	public AdminUserController(UserService userService) {
		this.userService = userService;
	}
	
	// HTTPのGETリクエストを受け取るメソッド
	@GetMapping
	// リクエストパラメータ「keyword」を取得（検索フォームなどから送信される値）
	// ページング設定を自動的に受け取る
	public String index(@RequestParam(name = "keyword", required = false) String keyword,
						@PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC)Pageable pageable,
						Model model) 
	{
		// ページングされたユーザー情報を保持する変数
		Page<User> userPage;
		
		// 部分検索一致を行い、検索結果をビューに渡す
		if (keyword != null && !keyword.isEmpty()) {
			userPage = userService.findUsersByNameLikeOrFuriganaLike(keyword, keyword, pageable);
		} else {
			userPage = userService.findAllUsers(pageable);  // キーワードがない場合はすべてのユーザーをページングして取得
		}
		
		model.addAttribute("userPage", userPage);  // 取得したユーザー情報をビューに渡す
		model.addAttribute("keyword", keyword);    // 検索キーワードを再表示するためにビューに渡す
		
		return "admin/users/index";
	}
	
	// 会員詳細ページ
	@GetMapping("/{id}")
	public String show(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes, Model model) {
		Optional<User> optionalUser = userService.findUserById(id);
		
		if (optionalUser.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "ユーザーが存在しません。");
			
			return "redirect:/admin/users";
		}
		
		User user = optionalUser.get();
		model.addAttribute("user", user);
		
		return "admin/users/show";
	}
}
