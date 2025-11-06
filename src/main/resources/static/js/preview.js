//画像ファイルを選択したらプレビューを表示させるスクリプトファイル

// HTML要素を取得し変数に代入
const imageInput = document.getElementById('imageFile');
const imagePreview = document.getElementById('imagePreview');

imageInput.addEventListener('change', () => {
	// ファイルが選択されているかどうか
	if (imageInput.files[0]) {
		let fileReader = new FileReader();
		// 読み込み完了時の処理
		fileReader.onload = () => {
			//HTMLに読み込む
			imagePreview.innerHTML = `<img src="${fileReader.result}" class="mb-3">`;
		}
		fileReader.readAsDataURL(imageInput.files[0]);
	} else {
		// 選択された画像がないときは中身を空にする
		imagePreview.innerHTML = '';
	}
})