

/**
 * @author Limna
 * @version 1.0
 * @created 27-Dec-2026 02:37:34
 */
public abstract class User {

	private int userId;
	private String name;
	private String email;
	private String phone;
	private String password;
	private boolean active;
	public Notification m_Notification;

	public User(){

	}

	public void finalize() throws Throwable {

	}
	/**
	 * 
	 * @param email
	 * @param password
	 */
	public boolean login(String email, String password){
		return false;
	}

	public void logout(){

	}

	/**
	 * 
	 * @param oldPassword
	 * @param newPassword
	 */
	public boolean changePassword(String oldPassword, String newPassword){
		return false;
	}

	/**
	 * 
	 * @param name
	 * @param phone
	 */
	public void updateProfile(String name, String phone){

	}
}//end User