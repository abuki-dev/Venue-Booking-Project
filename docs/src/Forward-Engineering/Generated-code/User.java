public abstract class User {
    private int userId;
    private String name;
    private String email;
    private String password;
    private String role;

    public boolean login() { return true; }
    public void register() {}
    public void updateProfile() {}
}
