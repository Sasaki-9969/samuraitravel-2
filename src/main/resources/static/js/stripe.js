// Stripe側にセッションのIDを渡してStripeの決済ページにリダイレクトさせる処理
const stripe = Stripe('pk_test_51SLgLM10WYlHMxyiE9w8umw8E02riPYEGUdwq9E0hMCzE5Y0CBufTm8jD3ICgC1cyEWT5fbGnrhTx0BAFBbMrUSC00SqVgUOB0');
const paymentButton = document.querySelector('#paymentButton');

paymentButton.addEventListener('click', ()=> {
	stripe.redirectToCheckout({
		sessionId: sessionId
	})
});