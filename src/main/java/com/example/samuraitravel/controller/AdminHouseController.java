// 管理者用の各種民宿ページ・機能を制御するためのコントローラ(管理者用の民宿一覧ページの表示)
package com.example.samuraitravel.controller;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.form.HouseEditForm;
import com.example.samuraitravel.form.HouseRegisterForm;
import com.example.samuraitravel.service.HouseService;

@Controller
@RequestMapping("/admin/houses") // ルートパスの基準値
public class AdminHouseController {
	// フィールドの宣言
	private final HouseService houseService;
	
	// コンストラクタインジェクション
	public AdminHouseController(HouseService houseService) {
		this.houseService = houseService;
	}
	
	// 民宿一覧ページと検索機能を表示するメソッド
	@GetMapping // パスを書かなくても@RequestMappingのURL（/admin/house）に紐づく  引数にアノテーションをつけることでページ情報を任意に設定できる
	public String index(@RequestParam(name = "keyword", required = false) String keyword,
						@PageableDefault(page = 0, size = 10, sort = "id", direction = Direction.ASC) Pageable pageable, Model model)
	{
		Page<House> housePage;  // サービスクラスからデータを取り出すための変数を宣言
		
		// keywordパラメータが存在する場合は部分一致検索を行う。そうでなければ通常通り全権のデータを取得する
		if (keyword != null && !keyword.isEmpty()) {
			housePage = houseService.findHousesByNameLike(keyword, pageable);
		} else {
			housePage = houseService.findAllHouses(pageable);
		}
		
		model.addAttribute("housePage", housePage); // ビューに渡す
		model.addAttribute("keyword", keyword);  // ビューに渡す
		
		return "admin/houses/index"; // 呼び出すビューのパス(index.html)
	}
	
	// 管理者用の民宿詳細ページの表示をするメソッド
	@GetMapping("/{id}")  // @PathVariableアノテーションをつけると、URLとidを紐づけられる
	public String show(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes, Model model) {
		Optional<House> optionalHouse = houseService.findHouseById(id);  // サービスクラスからfindHouseByIdメソッドを呼び出してidを渡している
		
		// 民宿が存在しない場合の処理（isEmptyは値が空であればtureになって、メッセージを表示して民宿一覧ページを返す）
		if (optionalHouse.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "民宿が存在しません。");
			
			return "redirect:/admin/houses"; // リダイレクト命令（URLに再度アクセスする）
		}
		
		House house = optionalHouse.get();   // House型のエンティティにアクセスするために、Optional<House>型からHouse型に変換する
		model.addAttribute("house", house);  // ビューに渡す
		
		return "admin/houses/show";  // 呼び出すビューのパス(show.html)
	}
	
	// 管理者用の民宿登録ページを表示するメソッド
	@GetMapping("/register")
	public String register(Model model) {
		model.addAttribute("houseRegisterForm", new HouseRegisterForm()); // ビューに渡す
		
		return "admin/houses/register"; // 呼び出すビューのパス(register.html)
	}
	
	
	// 民宿登録機能のメソッド
	@PostMapping("/create")
	public String create(@ModelAttribute @Validated HouseRegisterForm houseRegisterForm,
						BindingResult bindingResult,
						RedirectAttributes redirectAttributes,
						Model model)
	{	
		// エラーの場合、管理者用の民宿登録ページを再度表示
		if (bindingResult.hasErrors()) {
			model.addAttribute("houseRegisterForm", houseRegisterForm); // ビューに渡す
			
			return "admin/houses/register"; // 呼び出すビューのパス(register.html)
		}
		
		// エラーがなければ、フラッシュメッセージを表示して管理者用の民宿一覧ページにリダイレクトさせる
		houseService.createHouse(houseRegisterForm);
		redirectAttributes.addFlashAttribute("successMessage", "民宿を登録しました。");
		
		return "redirect:/admin/houses"; // 呼び出すビューのパス(register.html)
	}
	
	
	// 管理者用の民宿編集ページのメソッド
	@GetMapping("/{id}/edit") // @PathVariableアノテーションをつけると、URLとidを紐づけられる
	public String edit(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes, Model model) {
		Optional<House> optionalHouse = houseService.findHouseById(id); // サービスクラスからfindHouseByIdメソッドを呼び出してidを渡している
		
		// 民宿が存在しない場合の処理（isEmptyは値が空であればtureになって、メッセージを表示して民宿一覧ページを返す）
		if (optionalHouse.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "民宿が存在しません。");
			
			return "redirect:/admin/houses";
		}
		
		House house = optionalHouse.get(); // House型のエンティティにアクセスするために、Optional<House>型からHouse型に変換する
		
		// フォームクラスをインスタンス化（初期値として更新前の値を表示する）
		HouseEditForm houseEditForm = new HouseEditForm(house.getName(), null, house.getDescription(), house.getPrice(), house.getCapacity(), house.getPostalCode(), house.getAddress(), house.getPhoneNumber());
		
		// 生成したインスタンスをビューに渡す
		model.addAttribute("house", house);
		model.addAttribute("houseEditForm", houseEditForm);
		
		return "admin/houses/edit"; // 呼び出すビューのパス(edit.html)
	}
	
	// 民宿更新機能のページのメソッド
	@PostMapping("/{id}/update")
	public String update(@ModelAttribute @Validated HouseEditForm houseEditForm,
						BindingResult bindingResult,
						@PathVariable(name = "id") Integer id,
						RedirectAttributes redirectAttributes,
						Model model)
	{
		Optional<House> optionalHouse = houseService.findHouseById(id);
		
		if (optionalHouse.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "民宿が存在しません。");
			
			return "redirect:/admin/houses";
		}
		
		House house = optionalHouse.get();
		
		if (bindingResult.hasErrors()) {
			model.addAttribute("house", house);
			model.addAttribute("houseEditForm", houseEditForm);
			
			return "admin/houses/edit";
		}
		
		houseService.updateHouse(houseEditForm, house);
		redirectAttributes.addFlashAttribute("successMessage", "民宿情報を編集しました。");
		
		return "redirect:/admin/houses";
	}
	
	// 	民宿削除機能のメソッド
	@PostMapping("/{id}/delete")
	public String delete(@PathVariable(name = "id") Integer id, RedirectAttributes redirectAttributes) {
		Optional<House> optionalHouse = houseService.findHouseById(id);
		
		// optionalHouse（id)が空の場合
		if (optionalHouse.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "民宿が存在しません。");
			
			return "redirect:/admin/houses";
		}
		
		// 削除が成功した後の処理
		House house = optionalHouse.get();
		houseService.deleteHouse(house);
		redirectAttributes.addFlashAttribute("successMessage", "民宿を削除しました。");
		
		return "redirect:/admin/houses";
	}
}
