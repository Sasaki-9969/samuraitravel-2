// 民宿用のモデル（リポジトリ）
package com.example.samuraitravel.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.samuraitravel.entity.House;

//Housesテーブルの民宿用のモデル（リポジトリ）<エンティティのクラス型, 主キーのデータ型>
public interface HouseRepository extends JpaRepository<House, Integer>{
	//部分一致検索のメソッド
	public Page<House> findByNameLike(String keyword, Pageable pageable);
	
	// idカラムの値で降順に並べ替え、最初の1件を取得するメソッド（idが一番大きい民宿データ）
	public House findFirstByOrderByIdDesc();
	
	// 民宿名または目的地で検索メソッド(新着順)
	public Page<House> findByNameLikeOrAddressLikeOrderByCreatedAtDesc(String nameKeyword, String addressKeyword, Pageable pageable);
	
	// 民宿名または目的地で検索メソッド(宿泊料金が安い順)
	public Page<House> findByNameLikeOrAddressLikeOrderByPriceAsc(String nameKeyword, String addressKeyword, Pageable pageable);
	
	// エリア（都道府県） で検索するメソッド(新着順)
	public Page<House> findByAddressLikeOrderByCreatedAtDesc(String area, Pageable pageable);	
	
	// エリア（都道府県） で検索するメソッド(宿泊料金が安い順)
	public Page<House> findByAddressLikeOrderByPriceAsc(String area, Pageable pageable);
	
	// 1泊あたりの予算（～円以内） で検索するメソッド(新着順)
	public Page<House> findByPriceLessThanEqualOrderByCreatedAtDesc(Integer price, Pageable pageable);
	
	// 1泊あたりの予算（～円以内） で検索するメソッド(宿泊料金が安い順)
	public Page<House> findByPriceLessThanEqualOrderByPriceAsc(Integer price, Pageable pageable);
	
	// すべてのデータを取得するメソッド（新着順）
	public Page<House> findAllByOrderByCreatedAtDesc(Pageable pageable);
		
	// すべてのデータを取得するメソッド（宿泊料金が安い順）
	public Page<House> findAllByOrderByPriceAsc(Pageable pageable);
	
	// トップページに民宿を新着順に10件取得するメソッド
	public List<House> findTop8ByOrderByCreatedAtDesc();
	
	// すべての民宿を予約数が多い順に並べ替え、ページングされた状態で取得する
	@Query("SELECT h FROM House h LEFT JOIN h.reservations r GROUP BY h.id ORDER BY COUNT(r) DESC")
	List<House> findAllByOrderByReservationCountDesc(Pageable pageable);
}
