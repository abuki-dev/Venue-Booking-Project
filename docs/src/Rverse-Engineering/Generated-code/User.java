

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
		return active && this.email != null && this.email.equals(email)
				&& this.password != null && this.password.equals(password);
	}

	public void logout(){

	}

	/**
	 * 
	 * @param oldPassword
	 * @param newPassword
	 */
	public boolean changePassword(String oldPassword, String newPassword){
		if (password == null || !password.equals(oldPassword)
				|| newPassword == null || newPassword.isEmpty()) {
			return false;
		}
		password = newPassword;
		return true;
	}

	/**
	 * 
	 * @param name
	 * @param phone
	 */
	public void updateProfile(String name, String phone){
		this.name = name;
		this.phone = phone;
	}

	public User(int userId, String name, String email, String phone, String password, boolean active){
		this.userId = userId;
		this.name = name;
		this.email = email;
		this.phone = phone;
		this.password = password;
		this.active = active;
	}

	public int getUserId(){
		return userId;
	}

	public void setUserId(int userId){
		this.userId = userId;
	}

	public String getName(){
		return name;
	}

	public void setName(String name){
		this.name = name;
	}

	public String getEmail(){
		return email;
	}

	public void setEmail(String email){
		this.email = email;
	}

	public String getPhone(){
		return phone;
	}

	public void setPhone(String phone){
		this.phone = phone;
	}

	public String getPassword(){
		return password;
	}

	public void setPassword(String password){
		this.password = password;
	}

	public boolean isActive(){
		return active;
	}

	public void setActive(boolean active){
		this.active = active;
	}
}//end User