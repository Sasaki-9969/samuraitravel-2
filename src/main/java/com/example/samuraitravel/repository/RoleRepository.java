package com.example.samuraitravel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.samuraitravel.entity.Role;

// rolesテーブルの認可用リポジトリ（モデル）<エンティティのクラス型, 主キーのデータ型>
public interface RoleRepository extends JpaRepository<Role, Integer> {
	public Role findByName(String name); // ロール名でロールを検索するメソッド
}
