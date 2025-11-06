// カレンダーの表示範囲など、Flatpickrに関する各種設定

// 3か月後の日付を取得する
let maxDate = new Date();
maxDate = maxDate.setMonth(maxDate.getMonth() + 3);

// Flatpickrのインスタンスを生成する
flatpickr('#fromCheckinDateToCheckoutDate', {
	// カレンダーの設定を行う
	mode: "range",   // カレンダーのモード
	locale: 'ja',    // カレンダーの言語
	minDate: 'today',    // カレンダーで選択できる最小の日付
	maxDate: maxDate,    // カレンダーで選択できる最大の日付
	
	// カレンダーを閉じたときの処理
	onClose: function(selectedDates, dateStr, instance) {
		const dates = dateStr.split("から").map(s => s.trim());  // 文字列を分割
		if (dates.length === 2) {            // 2つの値が入っている場合は処理する
			document.querySelector("input[name='checkinDate']").value = dates[0];
			document.querySelector("input[name='checkoutDate']").value = dates[1];
		} else {
			document.querySelector("input[name='checkinDate']").value = '';
			document.querySelector("input[name='checkoutDate']").value = '';
		}
	}
});