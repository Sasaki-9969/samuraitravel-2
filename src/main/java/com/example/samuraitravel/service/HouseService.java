// 民宿用のサービス（モデル）
package com.example.samuraitravel.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.samuraitravel.entity.House;
import com.example.samuraitravel.form.HouseEditForm;
import com.example.samuraitravel.form.HouseRegisterForm;
import com.example.samuraitravel.repository.HouseRepository;

@Service
// リポジトリを呼び出してデータの処理を行う
public class HouseService {
	// フィールドの宣言
	private final HouseRepository houseRepository;
	
	//コンストラクタインジェクション
	public HouseService(HouseRepository houseRepository) {
		this.houseRepository = houseRepository;
	}
	
	// 登録済のすべての民宿をページングされた状態で取得する(検索メソッド）コントローラから呼び出すメソッド
	public Page<House> findAllHouses(Pageable pageable) {
		return houseRepository.findAll(pageable);
	}
	
	//指定されたキーワードを民宿名に含む民宿を、ページングされた状態で取得するメソッド
	public Page<House> findHousesByNameLike(String keyword, Pageable pageable) {
		return houseRepository.findByNameLike("%" + keyword + "%", pageable);    // リポジトリの検索メソッドを返す
	}
	
	// 民宿の詳細ページを作成（指定したidを持つ民宿を取得する）
	public Optional<House> findHouseById(Integer id) {
		return houseRepository.findById(id);
	}
	
	// 民宿のレコード数を取得する
	public long countHouses() {
		return houseRepository.count();
	}
	
	// idが最も大きい民宿を取得する
	public House findFirstHouseByOrderByIdDesc() {
		return houseRepository.findFirstByOrderByIdDesc();
	}
	
	// 指定されたキーワードを民宿名または住所に含む民宿を作成日時が新しい順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByCreatedAtDesc(String nameKeyword, String addressKeyword, Pageable pageable) {
		return houseRepository.findByNameLikeOrAddressLikeOrderByCreatedAtDesc("%" + nameKeyword + "%", "%" + addressKeyword + "%", pageable);
	}
	
	// 指定されたキーワードを民宿名または住所に含む民宿を宿泊料金が安い順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByNameLikeOrAddressLikeOrderByPriceAsc(String nameKeyword, String addressKeyword, Pageable pageable) {
		return houseRepository.findByNameLikeOrAddressLikeOrderByPriceAsc("%" + nameKeyword + "%", "%" + addressKeyword + "%", pageable);
	}
	
	// 指定されたキーワードを住所に含む民宿を作成日時が新しい順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByAddressLikeOrderByCreatedAtDesc(String area, Pageable pageable) {
		return houseRepository.findByAddressLikeOrderByCreatedAtDesc("%" + area + "%", pageable);
	}
	
	// 指定されたキーワードを住所に含む民宿を宿泊料金が安い順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByAddressLikeOrderByPriceAsc(String area, Pageable pageable) {
		return houseRepository.findByAddressLikeOrderByPriceAsc("%" + area + "%", pageable);
	}
	
	// 指定された宿泊料金以下の民宿を作成日時が新しい順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByPriceLessThanEqualOrderByCreatedAtDesc(Integer price, Pageable pageable) {
		return houseRepository.findByPriceLessThanEqualOrderByCreatedAtDesc(price, pageable);
	}
	
	// 指定された宿泊料金以下の民宿を宿泊料金が安い順に並べ替え、ページングされた状態で取得する
	public Page<House> findHousesByPriceLessThanEqualOrderByPriceAsc(Integer price, Pageable pageable) {
		return houseRepository.findByPriceLessThanEqualOrderByPriceAsc(price, pageable);
	}
	
	// すべての民宿を作成日時が新しい順に並べ替え、ページングされた状態で取得する
	public Page<House> findAllHousesByOrderByCreatedAtDesc(Pageable pageable) {
		return houseRepository.findAllByOrderByCreatedAtDesc(pageable);
	}
	
	// すべての民宿を宿泊料金が安い順に並べ替え、ページングされた状態で取得する
	public Page<House> findAllHousesByOrderByPriceAsc(Pageable pageable) {
		return houseRepository.findAllByOrderByPriceAsc(pageable);
	}
	
	// 作成日時が新しい順に8件の民宿を取得する
	public List<House> findTop8HousesByOrderByCreatedAtDesc() {
		return houseRepository.findTop8ByOrderByCreatedAtDesc();
	}
	
	// 予約数が多い順に3件の民宿を取得する
	public List<House> findTop3HousesByOrderByReservationCountDesc() {
		return houseRepository.findAllByOrderByReservationCountDesc(PageRequest.of(0, 3));
	}
	
	// 民宿登録機能を作成するメソッド(フォームから送信された民宿データをhousesテーブルに追加する)
	@Transactional
	public void createHouse(HouseRegisterForm houseRegisterForm) {
		// DBに保存するための新しいエンティティを作成（オブジェクト）
		House house = new House();
		// フォームから送られてきた画像を受け取る
		MultipartFile imageFile = houseRegisterForm.getImageFile();
		
		// 画像がアップロードされた場合の処理
		if(!imageFile.isEmpty()) {
			// 元のファイル名を取得
			String imageName = imageFile.getOriginalFilename();
			// 新しいファイル名を生成
			String hashedImageName = generateNewFileName(imageName);
			// 保存先のパスを指定
			Path filePath = Paths.get("src/main/resources/static/storage/" + hashedImageName);
			// ファイルをコピー
			copyImageFile(imageFile, filePath);
			// エンティティ（オブジェクト）にファイル名をセット
			house.setImageName(hashedImageName);
		}
		
		// フォームの各項目の入力内容を新しいエンティティにコピー
		house.setName(houseRegisterForm.getName());
		house.setDescription(houseRegisterForm.getDescription());
		house.setPrice(houseRegisterForm.getPrice());
		house.setCapacity(houseRegisterForm.getCapacity());
		house.setPostalCode(houseRegisterForm.getPostalCode());
		house.setAddress(houseRegisterForm.getAddress());
		house.setPhoneNumber(houseRegisterForm.getPhoneNumber());
		
		// DBに保存
		houseRepository.save(house);
	}
	
	
	// 民宿更新機能を作成するメソッド 更新対象Houseエンティティを引数で受け取る
	@Transactional
	public void updateHouse(HouseEditForm houseEditForm, House house) {
		MultipartFile imageFile = houseEditForm.getImageFile();
		
		if (!imageFile.isEmpty()) {
			String imageName = imageFile.getOriginalFilename();
			String hashedImageName = generateNewFileName(imageName);
			Path filePath = Paths.get("src/main/resources/static/storage/" + hashedImageName);
			copyImageFile(imageFile, filePath);
			house.setImageName(hashedImageName);
		}
		
		house.setName(houseEditForm.getName());
		house.setDescription(houseEditForm.getDescription());
		house.setPrice(houseEditForm.getPrice());
		house.setCapacity(houseEditForm.getCapacity());
		house.setPostalCode(houseEditForm.getPostalCode());
		house.setAddress(houseEditForm.getAddress());
		house.setPhoneNumber(houseEditForm.getPhoneNumber());
		
		houseRepository.save(house);
	}
	
	// 民宿削除機能のメソッド
	public void deleteHouse(House house) {
		houseRepository.delete(house);
	}
	
	// UUIDを使って生成したファイル名を返すメソッド（送信された画像を別名に変更）
	public String generateNewFileName(String fileName) {
		String[] fileNames = fileName.split("\\.");
		
		for (int i = 0; i < fileNames.length - 1; i++) {
			fileNames[i] = UUID.randomUUID().toString();
		}
		
		String hashedFileName = String.join(".", fileNames);
		
		return hashedFileName;
	}
	
	// 画像ファイルを指定したファイルにコピーするメソッド
	public void copyImageFile(MultipartFile imageFile, Path filePath) {
		try {
			Files.copy(imageFile.getInputStream(), filePath);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
	}
	
}
