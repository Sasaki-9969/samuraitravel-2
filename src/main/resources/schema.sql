--テーブルの作成をするファイル

--認可用テーブル（権限確認）
CREATE TABLE IF NOT EXISTS roles (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(50) NOT NULL
);

-- 認証用テーブル（本人確認）
CREATE TABLE IF NOT EXISTS users (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(50) NOT NULL,
	furigana VARCHAR(50) NOT NULL,
	postal_code VARCHAR(50) NOT NULL,
	address VARCHAR(255) NOT NULL,
	phone_number VARCHAR(50) NOT NULL,
	email VARCHAR(255) NOT NULL UNIQUE,
	password VARCHAR(255) NOT NULL,
	--	外部キー（ロールのID）
	role_id INT NOT NULL,
	--	ユーザーが有効かどうか
	enabled BOOLEAN NOT NULL,
	--	作成日時
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	--	更新日時
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	--	外部キーを定義
	FOREIGN KEY (role_id) REFERENCES roles (id)
);

-- メール認証用テーブル
CREATE TABLE IF NOT EXISTS verification_tokens (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	-- UNIQUEは値が重複できない
	user_id INT NOT NULL UNIQUE,
	-- メール認証リンクなどに使うランダムな文字列を保存する。（tokenカラムは確認用の文字列を保存する）
	token VARCHAR(255) NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	--	外部キーを定義
	FOREIGN KEY (user_id) REFERENCES users (id)
);

-- よくある質問（FAQ）用のテーブル
CREATE TABLE IF NOT EXISTS faqs (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	question VARCHAR(255) NOT NULL,
	answer VARCHAR(255) NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 民宿用のテーブル
CREATE tABLE IF NOT EXISTS houses (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	-- 民宿名
	name VARCHAR(50) NOT NULL,
	-- 民宿画像のファイル名
	image_name VARCHAR(255),
	-- 民宿の説明
	description VARCHAR(255) NOT NULL,
	-- 一泊あたりの宿泊料金
	price INT NOT NULL,
	-- 定員
	capacity INT NOT NULL,
	postal_code VARCHAR(50) NOT NULL,
	address VARCHAR(255) NOT NULL,
	phone_number VARCHAR(50) NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 民宿の予約機能用のテーブル
CREATE TABLE IF NOT EXISTS reservations (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	house_id INT NOT NULL,
	user_id INT NOT NULL,
	checkin_date DATE NOT NULL,
	checkout_date DATE NOT NULL,
	number_of_people INT NOT NULL,
	amount INT NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	-- housesテーブルのidと紐づける外部キー
	FOREIGN KEY (house_id) REFERENCES houses (id),
	-- usersテーブルのidと紐づける外部キー
	FOREIGN KEY (user_id) REFERENCES users (id)
);

-- 民宿のレビュー機能のテーブル
CREATE TABLE IF NOT EXISTS reviews (
	id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
	house_id INT NOT NULL,
	user_id INT NOT NULL,
	score INT NOT NULL,
	content TEXT NOT NULL,
	created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	-- house_idとuser_idが重複できないようにする
	UNIQUE (house_id, user_id),
	-- housesテーブルのidと紐づける外部キー
	FOREIGN KEY (house_id) REFERENCES houses (id),
	-- usersテーブルのidと紐づける外部キー
	FOREIGN KEY (user_id) REFERENCES users (id)
);

-- お気に入り機能のテーブル --
CREATE TABLE IF NOT EXISTS favorites (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    house_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE (house_id, user_id),
    FOREIGN KEY (house_id) REFERENCES houses (id),
    FOREIGN KEY (user_id) REFERENCES users (id)
);

