

/**
 * @author Limna
 * @version 1.0
 * @created 27-Dec-2026 02:37:34
 */
public class payment {

	private int paymentId;
	private String transactionId;
	private double amount;
	private String method;
	private String status;
	public Refund m_Refund;

	public payment(){

	}

	public void finalize() throws Throwable {

	}
	/**
	 * 
	 * @param gateway
	 */
	public boolean verifypayment(PaymentGateway gateway){
		return false;
	}
}//end payment