package de.haw.hamburg.sel.ex_ecommerce;

public interface PaymentStrategy {
	void collectPaymentDetails();
	
	boolean pay(int paymentAmount);

}
