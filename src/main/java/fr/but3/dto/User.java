package fr.but3.dto;

public class User {
    private String name;
    private String forname;
    private String email;
    private String password;

    private boolean isStaff;

    public User(String name, String forname, String email, String password, boolean isStaff) {
        this.name = name;
        this.forname = forname;
        this.email = email;
        this.password = password;
        this.isStaff = isStaff;
    }

    public String getName() {
        return name;
    }

    public String getForname() {
        return forname;
    }

    public String getEmail() {
        return email;
    }

    public boolean checkPassword(String hashPassowrd) {
        return password.equals(hashPassowrd);
    }

    public boolean isStaff() {
        return isStaff;
    }

}
