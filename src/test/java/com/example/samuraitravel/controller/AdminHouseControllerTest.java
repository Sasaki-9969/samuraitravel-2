// 管理者用の民宿一覧ページの動作確認 テストではメソッド名に日本語を使える
package com.example.samuraitravel.controller;

import static org.assertj.core.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.transaction.annotation.Transactional;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.service.HouseService;

@SpringBootTest          // コンテキスト（アプリの実際の実行環境に近い条件でテストが実行可能になる）
@AutoConfigureMockMvc    // MockMvcインスタンスを注入ができるようになる（MVCの動作を模倣）
@ActiveProfiles("test")  // テスト時に異なる設定ファイルを適用したい場合につける
public class AdminHouseControllerTest {
	@Autowired
	private MockMvc mockMvc;  // フィールドインジェクション(MockMvcインスタンスを注入)HTTPリクエストやHTTPレスポンスの結果を検証できるようになる
	
	@Autowired
	private HouseService houseService;
	
	// 民宿一覧ページ
	@Test
	public void 未ログインの場合は管理者用の民宿一覧ページからログインページにリダイレクトする() throws Exception {
		mockMvc.perform(get("/admin/houses"))                        // HTTPリクエストを送信して表示する(管理者用の民宿一覧ページにアクセスする)
			    // HTTPレスポンスが期待する内容かどうかを検証
			   .andExpect(status().is3xxRedirection())               // HTTPステータスコードが3で始まるリダイレクションである
			   .andExpect(redirectedUrl("http://localhost/login"));  // リダイレクト先のURLが"http://localhost/login"（ログインページ）である。
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com") // 引数に設定したユーザーとしてログインするという振る舞いができる
	public void  一般ユーザーとしてログイン済みの場合は管理者用の民宿一覧ページが表示されずに403エラーが発生する() throws Exception {
		mockMvc.perform(get("/admin/houses"))
			   .andExpect(status().isForbidden());  // 期待する内容（HTTPステータスコードが403 Forbidden）であるかを検証
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")  // 引数に設定したユーザーとしてログインするという振る舞いができる
	public void 管理者としてログイン済みの場合は管理者用の民宿一覧ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses"))
				// HTTPレスポンスが期待する内容かどうかを検証
			   .andExpect(status().isOk())                      // HTTPステータスコードが200 OKである
			   .andExpect(view().name("admin/houses/index"));  // 表示されたビューが"admin/houses/index"である
	}
	
	// 民宿詳細ページ
	@Test
	public void 未ログインの場合は管理者用の民宿詳細ページからログインページにリダイレクトする() throws Exception {
		mockMvc.perform(get("/admin/houses/1")) // IDが１の詳細ページにHTTPリクエストを送信
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("http://localhost/login"));
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿詳細ページが表示されずに403エラーが発生する() throws Exception {
		mockMvc.perform(get("/admin/houses/1"))
			.andExpect(status().isForbidden());
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	public void 管理者としてログイン済みの場合は管理者用の民宿詳細ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses/1"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin/houses/show")); // 表示されたビューが"admin/houses/show"である
	}
	
	// 民宿登録ページ
	@Test
	public void 未ログインの場合は管理者用の民宿登録ページからログインページにリダイレクトする() throws Exception {
		mockMvc.perform(get("/admin/houses/register"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("http://localhost/login"));
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿登録ページが表示されずに403エラーが発生する() throws Exception {
		mockMvc.perform(get("/admin/houses/register"))
			.andExpect(status().isForbidden());
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	public void 管理者としてログイン済みの場合は管理者用の民宿登録ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses/register"))
			.andExpect(status().isOk())
			.andExpect(view().name("admin/houses/register"));
	}
	
	
	// 民宿登録機能ページ
	@Test
	@Transactional // テストメソッドの実行後にデータベースの変更をロールバックする（テストメソッド実行前の状態に戻す）
	public void 未ログインの場合は民宿を登録せずにログインページにリダイレクトする() throws Exception {
		// テスト前のレコード数を取得する
		long countBefore = houseService.countHouses();
		
		// テスト用の画像ファイルデータを準備する
		Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName = filePath.getFileName().toString();
		String fileType = Files.probeContentType(filePath);
		byte[] fileBytes = Files.readAllBytes(filePath);
		
		// テスト用のファイルを用意(フォームから送信されたファイルを処理する)
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile",  // フォームのname属性の値
			fileName, 	  // ファイル名
			fileType,	  // ファイルの形式
			fileBytes	  // ファイルのバイト配列
		);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("http://localhost/login"));
		
		// テスト後のレコード数を取得する
		long countAfter = houseService.countHouses();
		
		// レコード数が変わっていないことを検証する
		assertThat(countAfter).isEqualTo(countBefore);
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を登録せずに403エラーが発生する() throws Exception {
		// テスト前のレコード数を取得する
		long countBefore = houseService.countHouses();
		
		// テスト用の画像ファイルデータを準備する
		Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName = filePath.getFileName().toString();
		String fileType = Files.probeContentType(filePath);
		byte[] fileBytes = Files.readAllBytes(filePath);
		
		// テスト用のファイルを用意(フォームから送信されたファイルを処理する)
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile",  // フォームのname属性の値
			fileName, 	  // ファイル名
			fileType,	  // ファイルの形式
			fileBytes	  // ファイルのバイト配列
		);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
			.andExpect(status().isForbidden());
		
		// テスト後のレコード数を取得する
		long countAfter = houseService.countHouses();
		
		// レコード数が変わっていないことを検証する
		assertThat(countAfter).isEqualTo(countBefore);
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿登録後に民宿一覧ページにリダイレクトする() throws Exception {
		// テスト前のレコード数を取得する
		long countBefore = houseService.countHouses();
		
		// テスト用の画像ファイルデータを準備する
		 Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		 String fileName = filePath.getFileName().toString();
		 String fileType = Files.probeContentType(filePath);
		 byte[] fileBytes = Files.readAllBytes(filePath);
		
		// テスト用のファイルを用意(フォームから送信されたファイルを処理する)
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile",  // フォームのname属性の値
			fileName, 	  // ファイル名
			fileType,	  // ファイルの形式
			fileBytes	  // ファイルのバイト配列
		);
		
		 mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/create").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/admin/houses"));
		
		// テスト後のレコード数を取得する
		long countAfter = houseService.countHouses();
		
		// レコード数が1つ増加していることを検証する
		assertThat(countAfter).isEqualTo(countBefore + 1);
		
		// idが最も大きいエンティティの各フィールドの値と、フォームの送信内容を比較
		House house = houseService.findFirstHouseByOrderByIdDesc();
		assertThat(house.getName()).isEqualTo("テスト民宿名");
		assertThat(house.getDescription()).isEqualTo("テスト説明");
		assertThat(house.getPrice()).isEqualTo(5000);
		assertThat(house.getCapacity()).isEqualTo(5);
		assertThat(house.getPostalCode()).isEqualTo("000-0000");
		assertThat(house.getAddress()).isEqualTo("テスト住所");
		assertThat(house.getPhoneNumber()).isEqualTo("000-000-000");
 	}
	
	
	// 民宿編集ページ
	@Test
	public void 未ログインの場合は管理者用の民宿編集ページからログインページにリダイレクトする() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit")) // IDが１の詳細ページにHTTPリクエストを送信
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("http://localhost/login"));
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	public void 一般ユーザーとしてログイン済みの場合は管理者用の民宿編集ページが表示されずに403エラーが発生する() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit"))
				.andExpect(status().isForbidden());
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	public void 管理者としてログイン済みの場合は管理者用の民宿編集ページが正しく表示される() throws Exception {
		mockMvc.perform(get("/admin/houses/1/edit"))
				.andExpect(status().isOk())
				.andExpect(view().name("admin/houses/edit")); // 表示されたビューが"admin/houses/edit"である
	}
	
	
	// 民宿更新ページ
	@Test
	@Transactional
	public void 未ログインの場合は民宿を更新せずにログインページにリダイレクトする() throws Exception {
		// テスト用の画像ファイルデータを準備する
		Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName = filePath.getFileName().toString();
		String fileType = Files.probeContentType(filePath);
		byte[] fileBytes = Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile", // フォームのname属性の値
			fileName,    // ファイル名
			fileType,    // ファイルの形式
			fileBytes    // ファイルのバイト配列
		);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("http://localhost/login"));
			
		// レコードが更新されていないことを検証する　idが1のエンティティ各フィールドの値とidが1の元のデータで比較
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
		House house = optionalHouse.get();
		assertThat(house.getName()).isEqualTo("SAMURAIの宿");
		assertThat(house.getDescription()).isEqualTo("最寄り駅から徒歩10分。自然豊かで閑静な場所にあります。長期滞在も可能です。");
		assertThat(house.getPrice()).isEqualTo(6000);
		assertThat(house.getCapacity()).isEqualTo(2);
		assertThat(house.getPostalCode()).isEqualTo("073-0145");
		assertThat(house.getAddress()).isEqualTo("北海道砂川市西五条南X-XX-XX");
		assertThat(house.getPhoneNumber()).isEqualTo("012-345-678");
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を更新せずに403エラーが発生する() throws Exception {
		// テスト用の画像ファイルデータを準備する
		Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName = filePath.getFileName().toString();
		String fileType = Files.probeContentType(filePath);
		byte[] fileBytes = Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile", // フォームのname属性の値
			fileName,    // ファイル名
			fileType,    // ファイルの形式
			fileBytes    // ファイルのバイト配列
		);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
				.with(csrf())
				.param("name", "テスト民宿名")
				.param("description", "テスト説明")
				.param("price", "5000")
				.param("capacity", "5")
				.param("postalCode", "000-0000")
				.param("address", "テスト住所")
				.param("phoneNumber", "000-000-000"))
			.andExpect(status().isForbidden());
		
		// レコードが更新されていないことを検証する　idが1のエンティティ各フィールドの値とidが1の元のデータで比較
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
		House house = optionalHouse.get();
		assertThat(house.getName()).isEqualTo("SAMURAIの宿");
		assertThat(house.getDescription()).isEqualTo("最寄り駅から徒歩10分。自然豊かで閑静な場所にあります。長期滞在も可能です。");
		assertThat(house.getPrice()).isEqualTo(6000);
		assertThat(house.getCapacity()).isEqualTo(2);
		assertThat(house.getPostalCode()).isEqualTo("073-0145");
		assertThat(house.getAddress()).isEqualTo("北海道砂川市西五条南X-XX-XX");
		assertThat(house.getPhoneNumber()).isEqualTo("012-345-678");
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿更新後に民宿詳細ページにリダイレクトする() throws Exception {
		// テスト用の画像ファイルデータを準備する
		Path filePath = Paths.get("src/main/resources/static/storage/house01.jpg");
		String fileName = filePath.getFileName().toString();
		String fileType = Files.probeContentType(filePath);
		byte[] fileBytes = Files.readAllBytes(filePath);
		
		MockMultipartFile imageFile = new MockMultipartFile(
			"imageFile", // フォームのname属性の値
			fileName,    // ファイル名
			fileType,    // ファイルの形式
			fileBytes    // ファイルのバイト配列
		);
		
		mockMvc.perform(MockMvcRequestBuilders.multipart("/admin/houses/1/update").file(imageFile)
			.with(csrf())
			.param("name", "テスト民宿名")
			.param("description", "テスト説明")
			.param("price", "5000")
			.param("capacity", "5")
			.param("postalCode", "000-0000")
			.param("address", "テスト住所")
			.param("phoneNumber", "000-000-000"))
		.andExpect(status().is3xxRedirection())
		.andExpect(redirectedUrl("/admin/houses"));
		
		// レコードが更新されていることを検証する idが1のエンティティ各フィールドの値とフォームの送信内容を比較
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
		House house = optionalHouse.get();
		assertThat(house.getName()).isEqualTo("テスト民宿名");
		assertThat(house.getDescription()).isEqualTo("テスト説明");
		assertThat(house.getPrice()).isEqualTo(5000);
		assertThat(house.getCapacity()).isEqualTo(5);
		assertThat(house.getPostalCode()).isEqualTo("000-0000");
		assertThat(house.getAddress()).isEqualTo("テスト住所");
		assertThat(house.getPhoneNumber()).isEqualTo("000-000-000");
	}
	
	// 民宿削除機能
	@Test
	@Transactional
	public void 未ログインの場合は民宿を削除せずにログインページにリダイレクトする() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))  // post送信・変更
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("http://localhost/login"));
		
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
	}
	
	@Test
	@WithUserDetails("taro.samurai@example.com")
	@Transactional
	public void 一般ユーザーとしてログイン済みの場合は民宿を削除せずに403エラーが発生する() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))
				.andExpect(status().isForbidden());
		
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isPresent();
	}
	
	@Test
	@WithUserDetails("hanako.samurai@example.com")
	@Transactional
	public void 管理者としてログイン済みの場合は民宿削除後に民宿一覧ページにリダイレクトする() throws Exception {
		mockMvc.perform(post("/admin/houses/1/delete").with(csrf()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/admin/houses"));
		
		Optional<House> optionalHouse = houseService.findHouseById(1);
		assertThat(optionalHouse).isEmpty();
	}
	
	
}

